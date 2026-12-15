//! KeePass groups as folders, and passkeys as KeePassXC and KeePassDX store them.

use base64::Engine;
use base64::engine::general_purpose::{STANDARD, URL_SAFE_NO_PAD};
use keepass::config::KdfConfig;
use keepass::db::fields as kp;
use keepass::{Database, DatabaseKey};

use super::*;
use crate::backend::{Backend, KdbxBackend};
use crate::clock::Hlc;
use crate::model::{Folder, Lww};
use crate::vault::login_entry;

const AT: Hlc = Hlc {
    ms: 1000,
    counter: 0,
    device: 1,
};

fn fast_database() -> Database {
    let mut database = Database::new();
    database.config.kdf_config = KdfConfig::Argon2id {
        iterations: 1,
        memory: 1024 * 1024,
        parallelism: 1,
        version: argon2_for_keepass::Version::Version13,
    };
    database
}

fn save(database: &Database) -> Vec<u8> {
    let mut bytes = Vec::new();
    database
        .save(&mut bytes, DatabaseKey::new().with_password("pw"))
        .unwrap();
    bytes
}

fn reopen(bytes: &[u8]) -> Database {
    Database::parse(bytes, DatabaseKey::new().with_password("pw")).unwrap()
}

/// Work > Mail holds "Inbox", Work holds "Wiki", the top level holds "Loose".
fn grouped() -> Vec<u8> {
    let mut database = fast_database();
    let mut root = database.root_mut();
    root.add_entry().set_unprotected(kp::TITLE, "Loose");
    let mut work = root.add_group();
    work.name = "Work".into();
    work.add_entry().set_unprotected(kp::TITLE, "Wiki");
    let mut mail = work.add_group();
    mail.name = "Mail".into();
    mail.add_entry().set_unprotected(kp::TITLE, "Inbox");
    save(&database)
}

fn by_title(backend: &dyn Backend, title: &str) -> crate::model::Entry {
    backend
        .entries(2000)
        .into_iter()
        .find(|e| e.common.title.v == title)
        .unwrap_or_else(|| panic!("{title} missing"))
}

fn folder_named<'a>(folders: &'a [Folder], name: &str) -> &'a Folder {
    folders
        .iter()
        .find(|f| f.name.v == name)
        .unwrap_or_else(|| panic!("no folder {name}"))
}

fn group_path(database: &Database, title: &str) -> String {
    let entry = database
        .iter_all_entries()
        .find(|e| e.get(kp::TITLE) == Some(title))
        .unwrap();
    let mut names = Vec::new();
    let mut group = Some(entry.parent().id());
    while let Some(id) = group {
        let g = database.group(id).unwrap();
        if id != database.root().id() {
            names.push(g.name.clone());
        }
        group = g.parent().map(|p| p.id());
    }
    names.reverse();
    names.join("/")
}

#[test]
fn groups_are_folders_in_place() {
    let backend = KdbxBackend::open(&grouped(), "pw".into(), None).unwrap();
    let folders = backend.folders(2000).unwrap();
    assert_eq!(folders.len(), 2);
    let work = folder_named(&folders, "Work");
    let mail = folder_named(&folders, "Mail");
    assert_eq!(work.parent.v, None);
    assert_eq!(mail.parent.v.as_deref(), Some(work.id.as_str()));
    // Ids are the form the app gives its own folders.
    assert_eq!(work.id.len(), 32);
    assert!(work.id.chars().all(|c| c.is_ascii_hexdigit()));

    assert_eq!(by_title(&backend, "Loose").common.folder.v, None);
    assert_eq!(
        by_title(&backend, "Wiki").common.folder.v.as_deref(),
        Some(work.id.as_str())
    );
    assert_eq!(
        by_title(&backend, "Inbox").common.folder.v.as_deref(),
        Some(mail.id.as_str())
    );
}

#[test]
fn the_recycle_bin_is_no_folder() {
    let mut backend = KdbxBackend::open(&grouped(), "pw".into(), None).unwrap();
    let loose = by_title(&backend, "Loose");
    backend.remove(&loose.id, 3000).unwrap();
    let folders = backend.folders(3000).unwrap();
    assert!(folders.iter().all(|f| f.name.v != "Recycle Bin"));
    assert_eq!(folders.len(), 2);
}

#[test]
fn moving_an_entry_moves_it_between_groups_without_history() {
    let mut backend = KdbxBackend::open(&grouped(), "pw".into(), None).unwrap();
    let folders = backend.folders(2000).unwrap();
    let mail = folder_named(&folders, "Mail").id.clone();

    let mut loose = by_title(&backend, "Loose");
    loose.common.folder = Lww::new(Some(mail.clone()), AT);
    backend.upsert(loose, 3000).unwrap();
    let mut inbox = by_title(&backend, "Inbox");
    inbox.common.folder = Lww::new(None, AT);
    backend.upsert(inbox, 3000).unwrap();
    // A folder the file does not have leaves the entry where it is.
    let mut wiki = by_title(&backend, "Wiki");
    wiki.common.folder = Lww::new(Some("00".repeat(16)), AT);
    backend.upsert(wiki, 3000).unwrap();

    let database = reopen(&backend.save().unwrap());
    assert_eq!(group_path(&database, "Loose"), "Work/Mail");
    assert_eq!(group_path(&database, "Inbox"), "");
    assert_eq!(group_path(&database, "Wiki"), "Work");
    let moved = database
        .iter_all_entries()
        .find(|e| e.get(kp::TITLE) == Some("Loose"))
        .unwrap();
    assert!(
        moved
            .history
            .as_ref()
            .is_none_or(|h| h.get_entries().is_empty())
    );
    assert!(moved.times.location_changed.is_some());
}

#[test]
fn new_entries_go_into_their_folder() {
    let mut backend = KdbxBackend::open(&grouped(), "pw".into(), None).unwrap();
    let work = folder_named(&backend.folders(2000).unwrap(), "Work")
        .id
        .clone();
    let mut entry = login_entry("New", "me", "pw-1", AT);
    entry.common.folder = Lww::new(Some(work), AT);
    backend.upsert(entry, 3000).unwrap();
    let database = reopen(&backend.save().unwrap());
    assert_eq!(group_path(&database, "New"), "Work");
}

fn folder(id: &str, name: &str, parent: Option<&str>) -> Folder {
    Folder {
        id: id.to_owned(),
        name: Lww::new(name.to_owned(), AT),
        parent: Lww::new(parent.map(str::to_owned), AT),
    }
}

#[test]
fn folders_made_renamed_moved_and_removed_reach_the_file() {
    let mut backend = KdbxBackend::open(&grouped(), "pw".into(), None).unwrap();
    let folders = backend.folders(2000).unwrap();
    let work = folder_named(&folders, "Work").clone();
    let mail = folder_named(&folders, "Mail").clone();

    // A new folder inside a new folder, listed child first: the parent is made first.
    let outer = "aa".repeat(16);
    let inner = "bb".repeat(16);
    backend
        .sync_folders(
            &[
                folder(&inner, "Inner", Some(&outer)),
                folder(&outer, "Outer", None),
                folder(&work.id, "Job", None),
            ],
            &[],
        )
        .unwrap();
    let mut entry = login_entry("Deep", "me", "pw", AT);
    entry.common.folder = Lww::new(Some(inner.clone()), AT);
    backend.upsert(entry, 3000).unwrap();

    // Mail moves to the top level, then Job is removed, with Wiki still in it.
    backend
        .sync_folders(
            &[folder(&mail.id, "Mail", None)],
            std::slice::from_ref(&work.id),
        )
        .unwrap();

    let folders = backend.folders(4000).unwrap();
    let names: Vec<&str> = folders.iter().map(|f| f.name.v.as_str()).collect();
    assert!(names.contains(&"Outer") && names.contains(&"Inner") && names.contains(&"Mail"));
    assert!(!names.contains(&"Job") && !names.contains(&"Work"));
    assert_eq!(folder_named(&folders, "Mail").parent.v, None);
    assert_eq!(folder_named(&folders, "Inner").id, inner);
    // The removed group's entry is gone from view with it.
    assert!(
        backend
            .entries(4000)
            .iter()
            .all(|e| e.common.title.v != "Wiki")
    );

    let database = reopen(&backend.save().unwrap());
    assert_eq!(group_path(&database, "Deep"), "Outer/Inner");
    assert_eq!(group_path(&database, "Inbox"), "Mail");
    // As KeePass deletes a group: into the recycle bin, entries and all.
    assert_eq!(group_path(&database, "Wiki"), "Recycle Bin/Job");
}

#[test]
fn a_folder_cannot_go_inside_itself() {
    let mut backend = KdbxBackend::open(&grouped(), "pw".into(), None).unwrap();
    let folders = backend.folders(2000).unwrap();
    let work = folder_named(&folders, "Work").clone();
    let mail = folder_named(&folders, "Mail").clone();
    let error = backend
        .sync_folders(&[folder(&work.id, "Work", Some(&mail.id))], &[])
        .unwrap_err();
    assert!(error.to_string().contains("inside itself"), "{error}");
}

// ---- passkeys ----

fn pem(der: &[u8]) -> String {
    let body = STANDARD.encode(der);
    let lines: Vec<&str> = body
        .as_bytes()
        .chunks(64)
        .map(|c| std::str::from_utf8(c).unwrap())
        .collect();
    format!(
        "-----BEGIN PRIVATE KEY-----\n{}\n-----END PRIVATE KEY-----\n",
        lines.join("\n")
    )
}

/// An entry as KeePassXC 2.8 writes a passkey: base64url ids, a PKCS#8 PEM key.
fn with_keepassxc_passkey(key_der: &[u8], credential_id: &[u8]) -> Vec<u8> {
    let mut database = fast_database();
    let mut root = database.root_mut();
    let mut entry = root.add_entry();
    entry.set_unprotected(kp::TITLE, "Example");
    entry.set_unprotected(kp::USERNAME, "me@example.com");
    entry.set_unprotected(kp::URL, "https://example.com");
    entry.set_unprotected(
        "KPEX_PASSKEY_CREDENTIAL_ID",
        URL_SAFE_NO_PAD.encode(credential_id),
    );
    entry.set_protected("KPEX_PASSKEY_PRIVATE_KEY_PEM", pem(key_der));
    entry.set_unprotected("KPEX_PASSKEY_RELYING_PARTY", "example.com");
    entry.set_unprotected("KPEX_PASSKEY_USERNAME", "me@example.com");
    entry.set_protected(
        "KPEX_PASSKEY_USER_HANDLE",
        URL_SAFE_NO_PAD.encode(b"user-1"),
    );
    entry.set_unprotected("Other", "kept");
    save(&database)
}

fn es256_key() -> (Vec<u8>, crate::model::Passkey) {
    let created = crate::passkey::create(
        "example.com",
        "Example",
        b"user-1",
        "me@example.com",
        true,
        1,
    )
    .unwrap();
    let der = URL_SAFE_NO_PAD
        .decode(created.passkey.private_key.expose())
        .unwrap();
    (der, created.passkey)
}

#[test]
fn a_keepassxc_passkey_imports_and_signs() {
    let (der, _) = es256_key();
    let bytes = with_keepassxc_passkey(&der, b"cred-1");
    let imported = kdbx::import(&bytes, "pw", None, AT).unwrap();
    let entry = &imported.entries[0].entry;
    let login = entry.login().unwrap();
    assert_eq!(login.passkeys.v.len(), 1);
    let passkey = &login.passkeys.v[0];
    assert_eq!(passkey.rp_id, "example.com");
    assert_eq!(passkey.user_name, "me@example.com");
    assert_eq!(passkey.credential_id, URL_SAFE_NO_PAD.encode(b"cred-1"));
    assert_eq!(passkey.user_handle, URL_SAFE_NO_PAD.encode(b"user-1"));
    let assertion = crate::passkey::sign(passkey, &[7; 32], true).unwrap();
    assert_eq!(assertion.user_handle, b"user-1");
    // Its fields are the passkey now, not custom fields; others stay.
    let names: Vec<&str> = entry
        .common
        .custom_fields
        .v
        .iter()
        .map(|f| f.name.as_str())
        .collect();
    assert_eq!(names, ["Other"]);
}

#[test]
fn a_passkey_wm_pass_cannot_sign_with_is_kept_as_fields() {
    // An Ed25519 key, which KeePassXC can make and WM Pass cannot sign with.
    let ed = hex_der("302e020100300506032b657004220420")
        .into_iter()
        .chain([9u8; 32])
        .collect::<Vec<_>>();
    let bytes = with_keepassxc_passkey(&ed, b"cred-2");
    let imported = kdbx::import(&bytes, "pw", None, AT).unwrap();
    let entry = &imported.entries[0].entry;
    assert!(entry.login().unwrap().passkeys.v.is_empty());
    assert!(
        entry
            .common
            .custom_fields
            .v
            .iter()
            .any(|f| f.name == "KPEX_PASSKEY_PRIVATE_KEY_PEM")
    );
    assert!(
        imported.skipped.iter().any(|s| s.contains("only ES256")),
        "{:?}",
        imported.skipped
    );
}

fn hex_der(text: &str) -> Vec<u8> {
    (0..text.len())
        .step_by(2)
        .map(|i| u8::from_str_radix(&text[i..i + 2], 16).unwrap())
        .collect()
}

#[test]
fn passkeys_in_place_read_and_write_as_keepassxc_does() {
    let (der, _) = es256_key();
    let bytes = with_keepassxc_passkey(&der, b"cred-1");
    let mut backend = KdbxBackend::open(&bytes, "pw".into(), None).unwrap();
    let example = by_title(&backend, "Example");
    assert_eq!(example.login().unwrap().passkeys.v.len(), 1);

    // Saving it unchanged leaves its fields as KeePassXC wrote them.
    backend.upsert(example, 3000).unwrap();
    let database = reopen(&backend.save().unwrap());
    let raw = database.iter_all_entries().next().unwrap();
    assert!(
        raw.get("KPEX_PASSKEY_PRIVATE_KEY_PEM")
            .unwrap()
            .ends_with("-----END PRIVATE KEY-----\n")
    );
    assert!(
        raw.history
            .as_ref()
            .is_none_or(|h| h.get_entries().is_empty())
    );

    // A passkey made in WM Pass goes into the file for KeePassXC to use.
    let (_, made) = es256_key();
    let mut entry = login_entry("Made here", "me", "", AT);
    entry.login_mut().unwrap().passkeys = Lww::new(vec![made.clone()], AT);
    backend.upsert(entry, 4000).unwrap();
    let database = reopen(&backend.save().unwrap());
    let raw = database
        .iter_all_entries()
        .find(|e| e.get(kp::TITLE) == Some("Made here"))
        .unwrap();
    assert_eq!(
        raw.get("KPEX_PASSKEY_CREDENTIAL_ID"),
        Some(made.credential_id.as_str())
    );
    assert_eq!(raw.get("KPEX_PASSKEY_RELYING_PARTY"), Some("example.com"));
    assert_eq!(
        raw.get("KPEX_PASSKEY_USER_HANDLE"),
        Some(made.user_handle.as_str())
    );
    let pem_text = raw.get("KPEX_PASSKEY_PRIVATE_KEY_PEM").unwrap();
    assert!(pem_text.starts_with("-----BEGIN PRIVATE KEY-----\n"));
    assert!(pem_text.lines().all(|line| line.len() <= 64));

    // And reads back as the same passkey.
    let backend = KdbxBackend::open(&backend.save().unwrap(), "pw".into(), None).unwrap();
    let back = by_title(&backend, "Made here");
    let passkey = &back.login().unwrap().passkeys.v[0];
    assert_eq!(passkey.credential_id, made.credential_id);
    assert_eq!(passkey.private_key.expose(), made.private_key.expose());
}

#[test]
fn removing_a_passkey_clears_its_fields() {
    let (der, _) = es256_key();
    let bytes = with_keepassxc_passkey(&der, b"cred-1");
    let mut backend = KdbxBackend::open(&bytes, "pw".into(), None).unwrap();
    let mut example = by_title(&backend, "Example");
    example.login_mut().unwrap().passkeys = Lww::new(Vec::new(), AT);
    backend.upsert(example, 3000).unwrap();
    let database = reopen(&backend.save().unwrap());
    let raw = database.iter_all_entries().next().unwrap();
    assert!(raw.fields.keys().all(|k| !k.starts_with("KPEX_PASSKEY")));
    assert_eq!(raw.get("Other"), Some("kept"));
}

#[test]
fn export_writes_the_passkey() {
    let (_, made) = es256_key();
    let mut entry = login_entry("Site", "me", "pw", AT);
    entry.login_mut().unwrap().passkeys = Lww::new(vec![made.clone()], AT);
    let bytes = kdbx::export(&[&entry], "pw").unwrap();
    let back = kdbx::import(&bytes, "pw", None, AT).unwrap();
    let passkeys = &back.entries[0].entry.login().unwrap().passkeys.v;
    assert_eq!(passkeys.len(), 1);
    assert_eq!(passkeys[0].credential_id, made.credential_id);
}
