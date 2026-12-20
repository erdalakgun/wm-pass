<script lang="ts" module>
  import { bytesOf, consumeText, pass } from '../engine/pass.svelte';
  import { prefs } from '../engine/prefs.svelte';
  import type { Detail, FieldView, KindSpec, RelatedView, StrengthView } from '../engine/types';
  import { GenState } from './gen.svelte';
  import { ui, type Editing } from './ui.svelte';

  export type EditorLoaded = {
    detail: Detail | null;
    body: string | null;
    spec: KindSpec | null;
    generated: string | null;
  };

  export async function loadEditor(editing: Editing): Promise<EditorLoaded> {
    if (editing.id) {
      const detail = await pass.detail(editing.id);
      const body = detail.fields.some((f) => f.key === 'body' && f.has_value)
        ? await pass.reveal('entry.reveal', { id: editing.id, field: 'body' }).catch(() => null)
        : null;
      return { detail, body, spec: null, generated: null };
    }

    const spec = (await pass.kinds()).find((k) => k.kind === editing.kind) ?? null;
    let generated: string | null = null;

    if (!editing.presetPassword && prefs.v.editor_generate && spec?.fields.some((f) => f.input === 'password')) {
      const made = new GenState();
      await made.roll();
      generated = made.value;
    }

    return { detail: null, body: null, spec, generated };
  }
</script>

<script lang="ts">
  import { untrack } from 'svelte';
  import HelpButton from '../help/HelpButton.svelte';
  import Btn from '../parts/Btn.svelte';
  import Dialog from '../parts/Dialog.svelte';
  import Field from '../parts/Field.svelte';
  import Fold from '../parts/Fold.svelte';
  import ScanDialog from '../parts/ScanDialog.svelte';
  import SavedWifiDialog from './SavedWifiDialog.svelte';
  import { host, type SavedNetwork } from '../engine/host';
  import Icon from '../parts/Icon.svelte';
  import IconBtn from '../parts/IconBtn.svelte';
  import Strength from '../parts/Strength.svelte';
  import Switch from '../parts/Switch.svelte';
  import Tile from '../parts/Tile.svelte';
  import { kindName, oklch } from '../engine/face';
  import { brands } from '../engine/brands.svelte';
  import { siteLine, titleFromSite, whenText } from '../engine/text';
  import { overlays } from '../parts/floating.svelte';
  import GenControls from './GenControls.svelte';
  import GenValue from './GenValue.svelte';
  import Pickers, { type PickerKind } from './Pickers.svelte';
  import AliasPicker from '../settings/AliasPicker.svelte';

  const TR: Record<string, string> = {
    'Close': 'Kapat',
    'Edit': 'Düzenle',
    'New': 'Yeni',
    'Save': 'Kaydet',
    'Saving…': 'Kaydediliyor…',
    'Cancel': 'İptal',
    'Name': 'Ad',
    'Untitled': 'Başlıksız',
    'Discard changes?': 'Değişiklikler iptal edilsin mi?',
    'Your edits to this item will be lost.': 'Bu öğede yaptığınız değişiklikler kaybolacak.',
    'Discard': 'Vazgeç',
    'the editor': 'düzenleyici',

    'Email or username': 'E-posta veya kullanıcı adı',
    'Network name': 'Ağ adı',
    'Not set': 'Belirtilmedi',
    'None': 'Yok',
    'Saved': 'Kaydedildi',
    'Saved. Click to change': 'Kaydedildi. Değiştirmek için dokunun.',
    'Saved. Type to replace': 'Kaydedildi. Değiştirmek için yazın.',
    'Saved. Type to replace the answer': 'Kaydedildi. Yanıtı değiştirmek için yazın.',
    'Value': 'Değer',
    'Generate': 'Oluştur',
    'Generate a key': 'Anahtar oluştur',
    'Generate password': 'Parola oluştur',
    'Use this': 'Bunu kullan',
    'Use an alias': 'Takma adres kullan',
    'Hide': 'Gizle',
    'Show': 'Göster',
    'Time to crack:': 'Tahmini kırılma süresi:',

    'More details': 'Diğer ayrıntılar',
    'Websites and apps': 'Siteler ve uygulamalar',
    'Website': 'İnternet sitesi',
    'App': 'Uygulama',
    'Remove website': 'Siteyi kaldır',
    'Add a website': 'Site ekle',
    'Goes with this login': 'Bu girişle ilişkili',
    'Passkeys': 'Geçiş anahtarları',
    'Passkey': 'Geçiş anahtarı',

    'One-time code': 'Tek kullanımlık kod',
    'Setup key or otpauth link': 'Kurulum anahtarı veya otpauth bağlantısı',
    'Scan its QR code': 'QR kodunu tara',
    'Notes': 'Notlar',
    'Edit notes': 'Notları düzenle',
    'More fields': 'Diğer alanlar',
    'Remove field': 'Alanı kaldır',
    'Add a field': 'Alan ekle',
    'Add a hidden field': 'Gizli alan ekle',
    'Security questions': 'Güvenlik soruları',
    'Question': 'Soru',
    'Answer': 'Yanıt',
    'Add a question': 'Soru ekle',

    'Organize': 'Düzenle',
    'Folder': 'Klasör',
    'Tags': 'Etiketler',
    'Icon': 'Simge',
    'Colour': 'Renk',
    'Favorite': 'Favori',
    'Your choice': 'Seçiminiz',
    'Automatic': 'Otomatik',
    'From the site': 'Siteden',
    'Folder, tags, icon, color and favorite': 'Klasör, etiketler, simge, renk ve favori',

    'Fill in from a QR code': 'QR kodundan doldur',
    'Pick a network saved on this computer': 'Bu bilgisayarda kayıtlı bir ağ seç',
    'Add a username and password': 'Kullanıcı adı ve parola ekle',
    'Keeps the code, and adds the login it belongs to': 'Kodu korur ve ilişkili giriş bilgilerini ekler.',
    'That code is not a Wi-Fi network.': 'Bu kod bir Wi-Fi ağına ait değil.',
    'That QR code holds no one-time code setup.': 'Bu QR kodunda tek kullanımlık kod kurulumu bulunmuyor.',
    'That is an export of several codes. Bring them in with Settings, Import.':
      'Bu, birden fazla kod içeren dışa aktarma dosyasıdır. Ayarlar, İçe aktar bölümünden ekleyin.',

    'Scan the network\'s code': 'Ağın QR kodunu tara',
    'A phone shows it under Wi-Fi, Share. A screenshot of it works too.':
      'Telefonda Wi-Fi, Paylaş bölümünde bulunur. Ekran görüntüsü de kullanılabilir.',
    'Scan the setup code': 'Kurulum kodunu tara',
    'The site shows it where you turn on two-factor sign-in. A screenshot of it works too.':
      'Site, iki aşamalı doğrulamayı açtığınız bölümde bu kodu gösterir. Ekran görüntüsü de kullanılabilir.',

    'Login': 'Giriş bilgisi',
    'Logins': 'Giriş bilgileri',
    'Note': 'Not',
    'Card': 'Kart',
    'Identity': 'Kimlik',
    'Recovery': 'Kurtarma',
    'Wi-Fi': 'Wi-Fi',
    'SSH key': 'SSH anahtarı',
    'API key': 'API anahtarı',
    'Database': 'Veritabanı',
    'Licence': 'Lisans',
    'Document': 'Belge',

    'Username': 'Kullanıcı adı',
    'Password': 'Parola',
    'Email': 'E-posta',
    'Phone': 'Telefon',
    'Title': 'Başlık',
    'Full name': 'Ad soyad',
    'Card number': 'Kart numarası',
    'Expiry': 'Son kullanma tarihi',
    'CVV': 'Güvenlik kodu',
    'Private key': 'Özel anahtar',
    'Public key': 'Açık anahtar',
    'Fingerprint': 'Parmak izi',
    'Provider': 'Sağlayıcı',
    'Key': 'Anahtar',
    'Host': 'Sunucu',
    'Port': 'Bağlantı noktası',
    'Product': 'Ürün',
    'Recovery phrase': 'Kurtarma ifadesi',
    'Security': 'Güvenlik',
    'Hidden network': 'Gizli ağ'
  };

  const isTurkish = $derived(prefs.language === 'tr');

  function t(text: string): string {
    return isTurkish ? (TR[text] ?? text) : text;
  }

  function fieldLabel(text: string): string {
    return t(text);
  }

  interface EditField {
    spec: FieldView;
    text: string;
    flag: boolean;
    millis: number | null;
    loaded: boolean;
    original: string;
    showing: boolean;
  }

  interface EditCustom {
    index: number | null;
    name: string;
    value: string;
    original: string;
    hidden: boolean;
    loaded: boolean;
    remove: boolean;
  }

  interface EditQuestion {
    index: number | null;
    question: string;
    answer: string;
  }

  interface EditSite {
    text: string;
    raw: Record<string, any> | null;
  }

  const MAIN_FIELDS: Record<string, string[]> = {
    card: ['holder', 'number', 'expiry', 'cvv'],
    identity: ['full_name', 'email', 'phone'],
    ssh: ['private_key', 'public_key'],
    api: ['provider', 'key'],
    database: ['engine', 'host', 'port', 'name', 'user', 'password'],
    licence: ['product', 'key'],
    recovery: ['form', 'phrase'],
    wifi: ['ssid', 'password']
  };

  let { editing, initial = null }: {
    editing: Editing;
    initial?: EditorLoaded | null;
  } = $props();

  const entryId = editing.id;
  let kind = $state(editing.kind);
  let detail = $state<Detail | null>(null);
  let fields = $state<EditField[]>([]);
  let title = $state(editing.presetTitle ?? '');
  let sites = $state<EditSite[]>([]);
  let apps = $state<Record<string, any>[]>([]);
  let customs = $state<EditCustom[]>([]);
  let questions = $state<EditQuestion[]>([]);
  let notes = $state('');
  let notesLoaded = $state(entryId === null);
  let notesOriginal = $state('');
  let otpSeed = $state(editing.presetOtp ?? '');
  let scanningOtp = $state(false);
  let otpNote = $state<string | null>(null);

  function otpScanned(texts: string[]) {
    scanningOtp = false;
    const link = texts.find((value) => value.startsWith('otpauth://'));

    if (link) {
      otpSeed = link;
      otpNote = null;
    } else if (texts.some((value) => value.startsWith('otpauth-migration://'))) {
      otpNote = 'That is an export of several codes. Bring them in with Settings, Import.';
    } else {
      otpNote = 'That QR code holds no one-time code setup.';
    }
  }

  let color = $state<string | null>(null);
  let icon = $state<string | null>(null);
  let folder = $state<string | null>(null);
  let favourite = $state(false);
  let tags = $state<string[]>([]);
  let ready = $state(false);
  let saving = $state(false);
  let error = $state<string | null>(null);
  let picker = $state<PickerKind | null>(null);
  let generating = $state<EditField | null>(null);
  let aliasFor = $state<EditField | null>(null);
  let gen = $state<GenState | null>(null);
  let titleInput = $state<HTMLInputElement | HTMLTextAreaElement>();
  let rating = $state<Record<string, StrengthView | null>>({});

  function makeField(spec: FieldView): EditField {
    return {
      spec,
      text: spec.secret
        ? ''
        : spec.input === 'date' || spec.input === 'toggle'
          ? ''
          : spec.value == null
            ? ''
            : String(spec.value),
      flag: spec.value === true,
      millis: typeof spec.value === 'number' && spec.input === 'date'
        ? spec.value
        : null,
      loaded: !spec.has_value,
      original: spec.secret ? '' : spec.value == null ? '' : String(spec.value),
      showing: false
    };
  }

  const start = untrack(() => initial);

  if (start) {
    fill(start);
  } else {
    $effect(() => {
      void loadEditor(untrack(() => editing)).then(fill);
    });
  }

  function fill(got: EditorLoaded) {
    const d = got.detail;

    if (entryId && d) {
      detail = d;
      title = d.title;
      fields = d.fields.map(makeField);

      for (const raw of d.sites) {
        const line = siteLine(raw);
        if (line?.app) apps.push(raw);
        else if (line) sites.push({ text: line.label, raw });
      }

      customs = d.custom_fields.map((c) => ({
        index: c.index,
        name: c.name,
        value: c.value ?? '',
        original: c.value ?? '',
        hidden: c.value === null,
        loaded: c.value !== null,
        remove: false
      }));

      questions = d.questions.map((question, index) => ({
        index,
        question,
        answer: ''
      }));

      color = d.color;
      icon = d.icon;
      folder = d.folder;
      favourite = d.favourite;
      tags = [...d.tags];

      const body = fields.find(
        (f) => f.spec.key === 'body' && f.spec.has_value
      );

      if (body && got.body !== null) {
        body.text = got.body;
        body.original = got.body;
        body.loaded = true;
      }
    } else if (!entryId) {
      fields = (got.spec?.fields ?? []).map((f) => {
        const field = makeField({
          ...f,
          has_value: false,
          value: null
        });

        if (f.input === 'choice' && f.choices.length) {
          field.text = f.choices[0];
        }

        return field;
      });

      if (kind === 'login') {
        sites.push({ text: '', raw: null });
      }

      const password = fields.find(
        (f) => f.spec.input === 'password'
      );

      if (editing.presetPassword && password) {
        password.text = editing.presetPassword;
      }

      const body = fields.find((f) => f.spec.key === 'body');

      if (editing.presetNote && body) {
        body.text = editing.presetNote;
      }

      if (got.generated && password) {
        password.text = got.generated;
      }
    }

    ready = true;

    if (!entryId && !title) {
      setTimeout(() => titleInput?.focus(), 30);
    }
  }

  function changed(f: EditField) {
    if (f.spec.input === 'toggle') {
      return f.flag !== (f.spec.value === true);
    }

    if (f.spec.input === 'date') {
      return f.millis !== (
        typeof f.spec.value === 'number'
          ? f.spec.value
          : null
      );
    }

    if (f.spec.secret) {
      return f.loaded && f.text !== f.original;
    }

    return f.text !== f.original;
  }

  const firstSite = $derived(sites[0]?.text ?? '');
  const siteTitle = $derived(titleFromSite(firstSite));

  const previewSite = $derived.by(() => {
    if (!firstSite.trim()) return detail?.site ?? null;

    try {
      return new URL(
        firstSite.includes('://')
          ? firstSite
          : `https://${firstSite}`
      ).hostname;
    } catch {
      return null;
    }
  });

  const dirty = $derived(
    fields.some(changed) ||
    title !== (detail?.title ?? editing.presetTitle ?? '') ||
    sites.some((s) =>
      s.raw === null
        ? s.text.trim() !== ''
        : siteLine(s.raw)?.label !== s.text
    ) ||
    (detail
      ? detail.sites.filter((s) => siteLine(s) && !siteLine(s)?.app).length !== sites.length
      : false) ||
    (detail
      ? JSON.stringify(detail.sites.filter((s) => siteLine(s)?.app)) !== JSON.stringify(apps)
      : apps.length > 0) ||
    (detail !== null && kind !== detail.kind) ||
    otpSeed !== '' ||
    (notesLoaded && notes !== notesOriginal) ||
    customs.some((c) =>
      c.index === null
        ? c.name !== '' || c.value !== ''
        : c.remove ||
          c.value !== c.original ||
          c.name !== detail?.custom_fields[c.index]?.name
    ) ||
    questions.some((q) => q.answer !== '') ||
    color !== (detail?.color ?? null) ||
    icon !== (detail?.icon ?? null) ||
    folder !== (detail?.folder ?? null) ||
    favourite !== (detail?.favourite ?? false) ||
    tags.join() !== (detail?.tags ?? []).join()
  );

  $effect(() => {
    ui.editorDirty = dirty;

    return () => {
      ui.editorDirty = false;
    };
  });

  function jsonValue(f: EditField) {
    if (f.spec.input === 'toggle') return f.flag;
    if (f.spec.input === 'date') return f.millis;

    if (f.spec.input === 'number') {
      const n = Number(f.text.trim());
      return f.text.trim() === '' || Number.isNaN(n) ? null : n;
    }

    return f.text;
  }

  function close() {
    ui.editing = null;
    if (!entryId) ui.showDetail = false;
  }

  async function leave() {
    if (dirty) {
      const yes = await overlays.ask({
        title: t('Discard changes?'),
        body: t('Your edits to this item will be lost.'),
        action: t('Discard'),
        danger: true
      });

      if (!yes) return;
    }

    close();
  }

  async function secretCall(method: string, args: unknown, text: string) {
    const bytes = bytesOf(text);

    try {
      await pass.change(method, args, { secret: bytes });
    } finally {
      bytes.fill(0);
    }
  }

  export async function save() {
    if (saving) return;

    saving = true;
    error = null;

    try {
      const finalTitle = title.trim() || siteTitle || 'Untitled';
      const plain = fields.filter((f) => !f.spec.secret && changed(f));
      const fieldsJson = Object.fromEntries(
        plain.map((f) => [f.spec.key, jsonValue(f)])
      );

      const newSites: Record<string, any>[] = [];

      for (const site of sites) {
        const typed = site.text.trim();
        if (!typed) continue;

        if (site.raw && siteLine(site.raw)?.label === typed) {
          newSites.push(site.raw);
        } else {
          newSites.push({
            Url: typed.includes('://') ? typed : `https://${typed}`
          });
        }
      }

      newSites.push(...apps);

      let id = entryId;

      if (!id) {
        const reply = await pass.change<{ id: string }>(
          'entry.create',
          {
            kind,
            title: finalTitle,
            color,
            folder,
            fields: fieldsJson,
            sites: newSites
          }
        );

        id = reply.json.id;
      } else {
        if (detail?.kind === 'otp' && kind === 'login') {
          await pass.change('entry.convert', { id, kind: 'login' });
        }

        if (plain.length) {
          await pass.change('entry.set', { id, fields: fieldsJson });
        }
      }

      for (const f of fields.filter((f) => f.spec.secret && changed(f))) {
        await secretCall(
          'entry.set_secret',
          { id, field: f.spec.key },
          f.text
        );
      }

      if (notesLoaded && notes !== notesOriginal) {
        await secretCall(
          'entry.set_secret',
          { id, field: 'notes' },
          notes
        );
      }

      if (otpSeed.trim()) {
        await secretCall(
          'entry.otp_set',
          {
            id,
            ...(kind === 'otp' ? { issuer: finalTitle } : {})
          },
          otpSeed
        );
      }

      for (const c of customs
        .filter((c) => c.remove && c.index !== null)
        .sort((a, b) => b.index! - a.index!)) {
        await pass.change('entry.custom_remove', {
          id,
          index: c.index
        });
      }

      for (const c of customs.filter((c) =>
        !c.remove &&
        c.name.trim() &&
        (
          c.index === null ||
          c.value !== c.original ||
          c.name !== detail?.custom_fields[c.index]?.name
        )
      )) {
        if (c.hidden && !c.loaded) continue;

        await secretCall(
          'entry.custom_set',
          {
            id,
            index: c.index,
            name: c.name.trim(),
            kind: c.hidden ? 'hidden' : 'text'
          },
          c.value
        );
      }

      for (const q of questions.filter((q) => q.answer && q.question.trim())) {
        await secretCall(
          'entry.question_set',
          {
            id,
            index: q.index,
            question: q.question.trim()
          },
          q.answer
        );
      }

      await pass.change('entry.common', {
        id,
        title: finalTitle,
        color,
        icon,
        folder,
        favourite,
        tags,
        ...(kind === 'login' ? { sites: newSites } : {})
      });

      if (!entryId && tags.length === 0 && prefs.v.auto_tag) {
        const site = await pass
          .view<{ site: string | null; site_source: string | null }>(
            'categorise.suggest',
            { id }
          )
          .then((r) => r.site_source === 'guess' ? null : r.site)
          .catch(() => null);

        if (site) {
          await pass.change('entry.common', {
            id,
            tags: [site]
          });
        }
      }

      ui.editing = null;
      ui.open(id!);
    } catch (failure: any) {
      error = failure.message;
    } finally {
      saving = false;
    }
  }

  async function load_secret(f: EditField) {
    if (entryId) {
      const text = await pass.reveal('entry.reveal', {
        id: entryId,
        field: f.spec.key
      });

      f.text = text;
      f.original = text;
    }

    f.loaded = true;
  }

  async function loadNotes() {
    if (detail?.has_notes) {
      const text = await pass.reveal('entry.reveal', {
        id: detail.id,
        field: 'notes'
      });

      notes = text;
      notesOriginal = text;
    }

    notesLoaded = true;
  }

  async function loadCustom(c: EditCustom) {
    if (entryId && c.index !== null) {
      const text = await pass.reveal('entry.reveal_custom', {
        id: entryId,
        index: c.index
      });

      c.value = text;
      c.original = text;
    }

    c.loaded = true;
  }

  async function newSshKey(f: EditField) {
    const reply = await pass.engine('ssh.new', { comment: title });

    f.text = consumeText(reply.secret);
    f.loaded = true;

    const pub = fields.find((x) => x.spec.key === 'public_key');
    const fp = fields.find((x) => x.spec.key === 'fingerprint');

    if (pub) pub.text = reply.json.public_key;
    if (fp) fp.text = reply.json.fingerprint;
  }

  async function becomeLogin() {
    const spec = (await pass.kinds()).find((k) => k.kind === 'login');
    if (!spec) return;

    fields = spec.fields.map((f) =>
      makeField({ ...f, has_value: false, value: null })
    );

    if (sites.length === 0) {
      sites.push({ text: '', raw: null });
    }

    kind = 'login';
  }

  let related = $state<RelatedView | null>(null);

  $effect(() => {
    if (!ready || kind !== 'login') return;

    void brands.ready;

    const name = title;
    const typed = sites.map((s) => s.text.trim()).filter(Boolean);
    const chosen = apps.map((a) => a.AndroidApp?.package as string).filter(Boolean);

    const timer = setTimeout(async () => {
      const brand = name.trim() ? brands.find(null, name) : null;

      const siteBrands = typed.flatMap((value) => {
        const found = brands.find(hostOf(value), '');
        return found ? [found.name] : [];
      });

      try {
        related = await pass.view<RelatedView>('related.find', {
          title: name,
          sites: typed,
          apps: chosen,
          brand: brand
            ? { name: brand.name, domains: brand.domains }
            : null,
          site_brands: siteBrands
        });
      } catch {
        related = null;
      }
    }, 300);

    return () => clearTimeout(timer);
  });

  function hostOf(typed: string) {
    try {
      return new URL(
        typed.includes('://') ? typed : `https://${typed}`
      ).hostname;
    } catch {
      return null;
    }
  }

  function addSite(site: string) {
    const blank = sites.find((s) => s.raw === null && !s.text.trim());

    if (blank) blank.text = site;
    else sites.push({ text: site, raw: null });
  }

  function addApp(pkg: string, name: string) {
    if (!apps.some((a) => a.AndroidApp?.package === pkg)) {
      apps.push({
        AndroidApp: {
          package: pkg,
          cert_sha256: null
        }
      });
    }

    if (!title) title = name;
  }

  function offered(f: EditField) {
    const options = f.spec.suggestions ?? [];
    const typed = f.text.trim().toLowerCase();

    if (!options.length || options.some((o) => o.toLowerCase() === typed)) {
      return [];
    }

    return options.filter(
      (o) => !typed || o.toLowerCase().includes(typed)
    );
  }

  let wifiHad: boolean | null = null;

  $effect(() => {
    if (!ready || kind !== 'wifi') return;

    const password = fields.find((f) => f.spec.key === 'password');
    const security = fields.find((f) => f.spec.key === 'security');

    if (!password || !security) return;

    const typed = password.loaded ? password.text !== '' : true;

    if (wifiHad === null) {
      wifiHad = typed;
      return;
    }

    if (typed === wifiHad) return;

    wifiHad = typed;

    if (typed && security.text === 'open') {
      security.text = 'wpa';
    }

    if (!typed && ['wpa', 'sae', 'wep'].includes(security.text)) {
      security.text = 'open';
    }
  });

  let scanningWifi = $state(false);
  let wifiNote = $state<string | null>(null);

  async function fillWifi(text: string): Promise<boolean> {
    const bytes = bytesOf(text);

    try {
      const reply = await pass.engine<{
        ssid: string;
        security: string;
        hidden: boolean;
      }>('wifi.parse', {}, { secret: bytes });

      const password = consumeText(reply.secret);

      const set = (key: string, value: string) => {
        const f = fields.find((x) => x.spec.key === key);
        if (f) f.text = value;
      };

      set('ssid', reply.json.ssid);
      set('security', reply.json.security);

      const pw = fields.find((x) => x.spec.key === 'password');

      if (pw) {
        pw.text = password;
        pw.loaded = true;
      }

      wifiHad = password !== '';

      const hidden = fields.find((x) => x.spec.key === 'hidden_ssid');

      if (hidden) hidden.flag = reply.json.hidden;
      if (!title && reply.json.ssid) title = reply.json.ssid;

      return true;
    } catch {
      return false;
    } finally {
      bytes.fill(0);
    }
  }

  let pickingSaved = $state(false);
  const canReadSaved = !!host().savedWifi;

  function fillSaved(network: SavedNetwork, password: string) {
    const set = (key: string, value: string) => {
      const f = fields.find((x) => x.spec.key === key);
      if (f) f.text = value;
    };

    set('ssid', network.ssid);
    set('security', network.security);

    const pw = fields.find((x) => x.spec.key === 'password');

    if (pw) {
      pw.text = password;
      pw.loaded = true;
    }

    wifiHad = password !== '';

    const hidden = fields.find((x) => x.spec.key === 'hidden_ssid');

    if (hidden) hidden.flag = network.hidden;
    if (!title) title = network.ssid;

    wifiNote = null;
  }

  async function wifiScanned(texts: string[]) {
    scanningWifi = false;

    for (const text of texts) {
      if (await fillWifi(text)) {
        wifiNote = null;
        return;
      }
    }

    wifiNote = 'That code is not a Wi-Fi network.';
  }

  async function ssidTyped(f: EditField) {
    if (!/^wifi:/i.test(f.text.trim())) return;

    const text = f.text;
    f.text = '';

    if (!(await fillWifi(text))) {
      f.text = text;
      wifiNote = 'That code is not a Wi-Fi network.';
    } else {
      wifiNote = null;
    }
  }

  function openGenerator(f: EditField) {
    gen = new GenState();
    generating = f;
    void gen.roll();
  }

  function rate(f: EditField) {
    const text = f.text;
    const key = f.spec.key;

    setTimeout(async () => {
      if (f.text !== text) return;

      if (!text) {
        rating = { ...rating, [key]: null };
        return;
      }

      const bytes = bytesOf(text);

      const view = await pass.engine<StrengthView>(
        'strength.assess',
        { context: title ? [title] : [] },
        { secret: bytes }
      );

      bytes.fill(0);
      rating = { ...rating, [key]: view.json };
    }, 120);
  }

  function hintOf(key: string) {
    const table: Record<string, string> = {
      username: 'Email or username',
      email: 'name@example.com',
      phone: '+1 555 0100',
      host: 'db.example.com',
      port: '5432',
      ssid: 'Network name'
    };

    return t(table[key] ?? 'Not set');
  }

  function isOpen(key: string, hasContent: boolean) {
    return hasContent || prefs.listOf('editor_open').includes(key);
  }

  function remember(key: string, hasContent: boolean, open: boolean) {
    if (prefs.v.editor_remember && !hasContent) {
      prefs.toggleInList('editor_open', key, open);
    }
  }

  const mainKeys = $derived(
    prefs.v.editor_fold_details ? MAIN_FIELDS[kind] : undefined
  );

  const mainRows = $derived(
    fields.filter((f) => !mainKeys || mainKeys.includes(f.spec.key))
  );

  const detailRows = $derived(
    fields.filter((f) => mainKeys && !mainKeys.includes(f.spec.key))
  );

  const dateText = (ms: number | null) =>
    ms ? new Date(ms).toISOString().slice(0, 10) : '';

  const hasContent = (f: EditField) =>
    !f.loaded || f.text !== '' || f.flag || f.millis !== null;

  const liveCustoms = $derived(
    customs.filter((c) => !c.remove).length
  );

  const folderName = $derived(
    pass.folders.find((f) => f.id === folder)?.name ?? 'None'
  );
</script>

{#snippet fieldEditor(f: EditField)}
  {@const spec = f.spec}

  {#if spec.input === 'toggle'}
    <div class="form-row">
      <span class="label">{fieldLabel(spec.label)}</span>
      <span>
        <Switch
          checked={f.flag}
          label={fieldLabel(spec.label)}
          onchange={(value) => (f.flag = value)}
        />
      </span>
    </div>

  {:else if spec.input === 'choice'}
    <div class="form-row">
      <span class="label">{fieldLabel(spec.label)}</span>

      <span class="gap wrap">
        {#each spec.choices as choice}
          <button
            type="button"
            class="chip"
            aria-pressed={f.text === choice}
            onclick={() => (f.text = choice)}
          >
            {choice.length <= 4
              ? choice.toUpperCase()
              : t(choice[0].toUpperCase() + choice.slice(1))}
          </button>
        {/each}
      </span>
    </div>

  {:else if spec.input === 'date'}
    <div class="form-row">
      <span class="label">{fieldLabel(spec.label)}</span>

      <div class="input" style="max-width:180px">
        <input
          type="date"
          aria-label={fieldLabel(spec.label)}
          value={dateText(f.millis)}
          onchange={(event) =>
            (
              f.millis = event.currentTarget.value
                ? new Date(event.currentTarget.value).getTime()
                : null
            )
          }
        />
      </div>
    </div>

  {:else if spec.secret && !f.loaded}
    <div class="form-row">
      <span class="label">{fieldLabel(spec.label)}</span>

      <span>
        <Btn
          label={t('Saved. Click to change')}
          onclick={() => load_secret(f)}
        />
      </span>
    </div>

  {:else if spec.input === 'multiline'}
    <div class="form-row top">
      <span class="label">{fieldLabel(spec.label)}</span>

      <Field
        bind:value={f.text}
        multiline
        rows={spec.key === 'body' ? 10 : 4}
        mono={spec.secret}
        placeholder={spec.key === 'body' ? '' : hintOf(spec.key)}
        label={fieldLabel(spec.label)}
      >
        {#snippet trail()}
          {#if spec.key === 'private_key'}
            <IconBtn
              icon="casino"
              label={t('Generate a key')}
              size={16}
              onclick={() => newSshKey(f)}
            />
          {/if}
        {/snippet}
      </Field>
    </div>

  {:else}
    <div class="form-row">
      <span class="label">{fieldLabel(spec.label)}</span>

      <div>
        <Field
          bind:value={f.text}
          type={spec.secret && !f.showing ? 'password' : 'text'}
          mono={spec.secret}
          placeholder={hintOf(spec.key)}
          label={fieldLabel(spec.label)}
          oninput={() => {
            if (spec.input === 'password') rate(f);
            if (kind === 'wifi' && spec.key === 'ssid') {
              void ssidTyped(f);
            }
          }}
        >
          {#snippet trail()}
            {#if spec.secret && f.text}
              <IconBtn
                icon={f.showing ? 'visibility_off' : 'visibility'}
                label={f.showing ? t('Hide') : t('Show')}
                size={16}
                onclick={() => (f.showing = !f.showing)}
              />
            {/if}

            {#if spec.input === 'password'}
              <IconBtn
                icon="casino"
                label={t('Generate')}
                size={16}
                on
                onclick={() => openGenerator(f)}
              />
            {/if}

            {#if spec.key === 'username'}
              <IconBtn
                icon="alternate_email"
                label={t('Use an alias')}
                size={16}
                on
                onclick={() => (aliasFor = f)}
              />
            {/if}
          {/snippet}
        </Field>

        {#if !spec.secret && offered(f).length}
          <div class="gap wrap" style="padding-top:6px">
            {#each offered(f) as option (option)}
              <button
                type="button"
                class="chip"
                onclick={() => (f.text = option)}
              >
                {option}
              </button>
            {/each}
          </div>
        {/if}

        {#if spec.input === 'password' &&
          f.loaded &&
          f.text &&
          rating[spec.key]}
          {@const s = rating[spec.key]!}

          <div style="padding-top:5px">
            <Strength score={s.score} />

            <p
              class="small"
              class:danger-text={s.score < 2}
              class:dim={s.score >= 2}
              style="padding-top:3px"
            >
              {s.warning || `${t('Time to crack:')} ${s.crack_slow_hash}`}
            </p>
          </div>
        {/if}
      </div>
    </div>
  {/if}
{/snippet}

<div class="detail-bar" data-tauri-drag-region>
  <IconBtn
    icon="close"
    label={t('Close')}
    onclick={leave}
  />

  <span
    class="grow"
    style="font-weight:600"
    data-tauri-drag-region
  >
    {entryId ? t('Edit') : t('New')}
    {t(kindName(kind))}
  </span>

  <HelpButton
    id="screen.editor"
    title={t('the editor')}
  />

  <span
    data-help-anchor="editor.save"
    style="display:flex"
  >
    <Btn
      label={saving ? t('Saving…') : t('Save')}
      variant="primary"
      disabled={!ready || saving || (!dirty && !!entryId)}
      onclick={save}
    />
  </span>
</div>

<div class="detail-body scroll">
  <div class="detail-inner">

    <div
      class="form-row"
      style="padding-bottom:8px"
      data-help-anchor="editor.name"
    >
      <span style="justify-self:end">
        <Tile
          title={title || siteTitle}
          site={previewSite}
          {kind}
          label={color}
          {icon}
          size={36}
        />
      </span>

      <div>
        <Field
          bind:value={title}
          bind:ref={titleInput}
          placeholder={siteTitle || t('Name')}
          label={t('Name')}
        />

        {#if !title &&
          related?.name &&
          related.name.toLowerCase() !== siteTitle.toLowerCase()}
          <div class="gap wrap" style="padding-top:6px">
            <button
              type="button"
              class="chip"
              onclick={() => (title = related!.name!)}
            >
              {related.name}
            </button>
          </div>
        {/if}
      </div>
    </div>

    {#if ready}
      <div data-help-anchor="editor.fields">
        {#each mainRows as f (f.spec.key)}
          {@render fieldEditor(f)}
        {/each}
      </div>

      {#if kind === 'wifi'}
        <div class="form-row">
          <span class="label"></span>

          <span class="gap wrap">
            <Btn
              label={t('Fill in from a QR code')}
              icon="qr_code_scanner"
              variant="quiet"
              onclick={() => (scanningWifi = true)}
            />

            {#if canReadSaved}
              <Btn
                label={t('Pick a network saved on this computer')}
                icon="wifi"
                variant="quiet"
                onclick={() => (pickingSaved = true)}
              />
            {/if}
          </span>
        </div>

        {#if wifiNote}
          <p class="dim small">{t(wifiNote)}</p>
        {/if}
      {/if}

      {#if kind === 'otp'}
        <div class="form-row">
          <span class="label"></span>

          <span
            class="stack"
            style="gap:2px;align-items:flex-start"
          >
            <Btn
              label={t('Add a username and password')}
              icon="person"
              variant="quiet"
              onclick={becomeLogin}
            />

            <span class="dim small">
              {t('Keeps the code, and adds the login it belongs to')}
            </span>
          </span>
        </div>
      {/if}

      <div data-help-anchor="editor.folds">

        {#if detailRows.length > 0}
          {@const content = detailRows.some(hasContent)}

          <Fold
            title={t('More details')}
            summary={detailRows.map((f) => fieldLabel(f.spec.label)).join(', ')}
            open={isOpen('details', content)}
            ontoggle={(open) => remember('details', content, open)}
          >
            {#each detailRows as f (f.spec.key)}
              {@render fieldEditor(f)}
            {/each}
          </Fold>
        {/if}

        {#if kind === 'login'}
          {@const content = firstSite !== '' || sites.length > 1 || apps.length > 0}
          {@const appNames = apps.map((app) => siteLine(app)?.label ?? '')}
          {@const offers = related ? [...related.sites, ...related.apps.map((app) => app.name)] : []}
          {@const summary = [firstSite, ...appNames].filter(Boolean).join(', ') || (offers.length ? `Suggests ${offers.slice(0, 3).join(', ')}` : null)}

          <Fold
            title={t('Websites and apps')}
            {summary}
            open={isOpen('sites', content)}
            ontoggle={(open) => remember('sites', content, open)}
          >
            {#each sites as site, index}
              <div class="form-row">
                <span class="label">{t('Website')}</span>

                <Field
                  bind:value={site.text}
                  placeholder="example.com"
                  label={t('Website')}
                >
                  {#snippet trail()}
                    {#if sites.length > 1 || site.text}
                      <IconBtn
                        icon="close"
                        label={t('Remove website')}
                        size={14}
                        onclick={() => sites.splice(index, 1)}
                      />
                    {/if}
                  {/snippet}
                </Field>
              </div>
            {/each}

            {#each apps as app, index (app.AndroidApp?.package)}
              {@const line = siteLine(app)}

              <div class="form-row">
                <span class="label">{t('App')}</span>

                <span class="gap" style="min-width:0">
                  <span class="grow ell">
                    {line?.label}

                    {#if line && line.label !== line.app}
                      <span
                        class="dim small"
                        style="display:block"
                      >
                        {line.app}
                      </span>
                    {/if}
                  </span>

                  <IconBtn
                    icon="close"
                    label={isTurkish
                      ? `${line?.label ?? 'uygulama'} kaldır`
                      : `Remove ${line?.label ?? 'app'}`}
                    size={14}
                    onclick={() => apps.splice(index, 1)}
                  />
                </span>
              </div>
            {/each}

            <Btn
              label={t('Add a website')}
              icon="add"
              variant="quiet"
              onclick={() => sites.push({ text: '', raw: null })}
            />

            {#if related && (related.sites.length || related.apps.length)}
              <div style="padding:8px 0 4px">
                <p
                  class="dim small gap"
                  style="gap:6px;padding-bottom:6px"
                >
                  <Icon name="auto_awesome" size={14} />
                  {t('Goes with this login')}
                </p>

                <div class="gap wrap">
                  {#each related.sites as site (site)}
                    <button
                      type="button"
                      class="chip"
                      onclick={() => addSite(site)}
                    >
                      <Icon name="language" size={14} />
                      {site}
                    </button>
                  {/each}

                  {#each related.apps as app (app.package)}
                    <button
                      type="button"
                      class="chip"
                      title={app.package}
                      onclick={() => addApp(app.package, app.name)}
                    >
                      <Icon name="smartphone" size={14} />
                      {app.name}
                    </button>
                  {/each}
                </div>
              </div>
            {/if}
          </Fold>
        {/if}

        {#if kind === 'login' && detail?.passkeys.length}
          <Fold
            title={t('Passkeys')}
            summary={String(detail.passkeys.length)}
            open={isOpen('passkeys', false)}
            ontoggle={(open) => remember('passkeys', false, open)}
          >
            {#each detail.passkeys as key (key.credential_id)}
              <div class="form-row">
                <span class="label">{t('Passkey')}</span>

                <span class="ell">
                  {key.rp_id}

                  <span class="dim small" style="display:block">
                    {[
                      key.user_name,
                      key.created_ms > 0
                        ? isTurkish
                          ? `oluşturulma ${whenText(key.created_ms)}`
                          : `made ${whenText(key.created_ms)}`
                        : ''
                    ].filter(Boolean).join(', ')}
                  </span>
                </span>
              </div>
            {/each}

            <p class="dim small" style="padding-top:6px">
              {#if isTurkish}
                Bir sitede WM Pass geçiş anahtarı sağlayıcısı olarak
                seçildiğinde site yeni bir geçiş anahtarı ekleyebilir.
                Geçiş anahtarının özel bölümü WM Pass dışına çıkmadığı
                için elle yazılamaz, kopyalanamaz veya değiştirilemez.
              {:else}
                A site adds a passkey when you create one there with WM Pass
                as your passkey provider. A passkey cannot be typed in,
                copied or changed, since its private half never leaves WM Pass.
              {/if}
            </p>
          </Fold>
        {/if}

        {#if kind === 'login' || kind === 'otp'}
          {@const content = kind === 'otp' || !!detail?.otp || otpSeed !== ''}

          <Fold
            title={t('One-time code')}
            summary={detail?.otp ? t('Saved') : null}
            open={isOpen('otp', content)}
            ontoggle={(open) => remember('otp', content, open)}
          >
            <div class="form-row">
              <span class="label">
                {t('Setup key or otpauth link')}
              </span>

              <Field
                bind:value={otpSeed}
                mono
                placeholder={detail?.otp
                  ? t('Saved. Type to replace')
                  : 'JBSWY3DPEHPK3PXP'}
                label={t('Setup key or otpauth link')}
              />
            </div>

            <div class="form-row">
              <span class="label"></span>

              <Btn
                label={t('Scan its QR code')}
                icon="qr_code_scanner"
                variant="quiet"
                onclick={() => (scanningOtp = true)}
              />
            </div>

            {#if otpNote}
              <p class="dim small">{t(otpNote)}</p>
            {/if}
          </Fold>
        {/if}

        {#if kind !== 'note'}
          {@const content = !!detail?.has_notes || notes !== ''}

          <Fold
            title={t('Notes')}
            summary={detail?.has_notes ? t('Saved') : null}
            open={isOpen('notes', content)}
            ontoggle={(open) => remember('notes', content, open)}
          >
            {#if notesLoaded || !detail?.has_notes}
              <Field
                bind:value={notes}
                multiline
                rows={4}
                placeholder={t('Notes')}
                label={t('Notes')}
              />
            {:else}
              <Btn
                label={t('Edit notes')}
                icon="edit"
                variant="quiet"
                onclick={loadNotes}
              />
            {/if}
          </Fold>
        {/if}

        <Fold
          title={t('More fields')}
          summary={liveCustoms ? String(liveCustoms) : null}
          open={isOpen('custom', liveCustoms > 0)}
          ontoggle={(open) => remember('custom', liveCustoms > 0, open)}
        >
          {#each customs as custom}
            {#if !custom.remove}
              <div
                class="gap"
                style="padding:3px 0;align-items:flex-start"
              >
                <div style="width:130px;flex:none">
                  <Field
                    bind:value={custom.name}
                    placeholder={t('Name')}
                  />
                </div>

                <div class="grow">
                  {#if custom.hidden && !custom.loaded}
                    <Btn
                      label={t('Saved. Click to change')}
                      onclick={() => loadCustom(custom)}
                    />
                  {:else}
                    <Field
                      bind:value={custom.value}
                      placeholder={t('Value')}
                      mono={custom.hidden}
                      type={custom.hidden ? 'password' : 'text'}
                    />
                  {/if}
                </div>

                <IconBtn
                  icon="close"
                  label={t('Remove field')}
                  size={16}
                  onclick={() => (custom.remove = true)}
                />
              </div>
            {/if}
          {/each}

          <div class="gap">
            <Btn
              label={t('Add a field')}
              icon="add"
              variant="quiet"
              onclick={() => customs.push({
                index: null,
                name: '',
                value: '',
                original: '',
                hidden: false,
                loaded: true,
                remove: false
              })}
            />

            <Btn
              label={t('Add a hidden field')}
              icon="visibility_off"
              variant="quiet"
              onclick={() => customs.push({
                index: null,
                name: '',
                value: '',
                original: '',
                hidden: true,
                loaded: true,
                remove: false
              })}
            />
          </div>
        </Fold>

        {#if kind === 'login'}
          {@const content = questions.length > 0}

          <Fold
            title={t('Security questions')}
            summary={questions.length ? String(questions.length) : null}
            open={isOpen('questions', content)}
            ontoggle={(open) => remember('questions', content, open)}
          >
            {#each questions as question}
              <div
                class="stack"
                style="gap:4px;padding:4px 0"
              >
                <Field
                  bind:value={question.question}
                  placeholder={t('Question')}
                />

                <Field
                  bind:value={question.answer}
                  mono
                  placeholder={question.index !== null
                    ? t('Saved. Type to replace the answer')
                    : t('Answer')}
                />
              </div>
            {/each}

            <Btn
              label={t('Add a question')}
              icon="add"
              variant="quiet"
              onclick={() => questions.push({
                index: null,
                question: '',
                answer: ''
              })}
            />
          </Fold>
        {/if}

        <Fold
          title={t('Organize')}
          summary={t('Folder, tags, icon, color and favorite')}
          open={isOpen('organise', false)}
          ontoggle={(open) => remember('organise', false, open)}
        >
          <div class="form-row">
            <span class="label">{t('Folder')}</span>
            <span>
              <Btn
                label={folderName === 'None' ? t('None') : folderName}
                icon="folder"
                onclick={() => (picker = 'folder')}
              />
            </span>
          </div>

          <div class="form-row">
            <span class="label">{t('Tags')}</span>
            <span>
              <Btn
                label={tags.length ? tags.join(', ') : t('None')}
                icon="sell"
                onclick={() => (picker = 'tags')}
              />
            </span>
          </div>

          <div class="form-row">
            <span class="label">{t('Icon')}</span>
            <span>
              <Btn
                label={icon ? t('Your choice') : t('Automatic')}
                icon="image"
                onclick={() => (picker = 'icon')}
              />
            </span>
          </div>

          <div class="form-row">
            <span class="label">{t('Colour')}</span>
            <span>
              <Btn
                label={color ? t('Your choice') : t('From the site')}
                onclick={() => (picker = 'colour')}
              >
                {#if color && !Number.isNaN(Number(color))}
                  <span
                    style="width:12px;height:12px;border-radius:50%;background:{oklch(0.58, 0.11, Number(color))}"
                  ></span>
                {/if}
              </Btn>
            </span>
          </div>

          <div class="form-row">
            <span class="label">{t('Favorite')}</span>
            <span>
              <Switch
                checked={favourite}
                label={t('Favorite')}
                onchange={(value) => (favourite = value)}
              />
            </span>
          </div>
        </Fold>
      </div>
    {/if}

    {#if error}
      <p
        class="danger-text"
        style="padding-top:10px"
      >
        {t(error)}
      </p>
    {/if}
  </div>
</div>

{#if picker === 'folder'}
  <Pickers
    kind="folder"
    current={folder}
    onclose={() => (picker = null)}
    onpick={(value) => (folder = value)}
  />
{:else if picker === 'tags'}
  <Pickers
    kind="tags"
    current={tags}
    onclose={() => (picker = null)}
    onpick={(value) => (tags = value)}
  />
{:else if picker === 'colour'}
  <Pickers
    kind="colour"
    current={color}
    look={{ title: title || siteTitle, site: previewSite, kind, color, icon }}
    onclose={() => (picker = null)}
    onpick={(value) => (color = value)}
  />
{:else if picker === 'icon'}
  <Pickers
    kind="icon"
    current={icon}
    look={{ title: title || siteTitle, site: previewSite, kind, color, icon }}
    onclose={() => (picker = null)}
    onpick={(value) => (icon = value)}
  />
{/if}

{#if generating && gen}
  <Dialog
    title={t('Generate password')}
    wide
    onclose={() => (generating = null)}
  >
    <div class="stack" style="gap:12px">
      <div>
        <GenValue state={gen} />
      </div>

      <GenControls state={gen} />
    </div>

    {#snippet foot()}
      <Btn
        label={t('Cancel')}
        onclick={() => (generating = null)}
      />

      <Btn
        label={t('Use this')}
        variant="primary"
        onclick={() => {
          const field = generating!;
          field.loaded = true;
          field.text = gen!.value;
          field.showing = true;
          rate(field);
          generating = null;
        }}
      />
    {/snippet}
  </Dialog>
{/if}

{#if aliasFor}
  <AliasPicker
    hint={title}
    onclose={() => (aliasFor = null)}
    onpick={(address) => {
      aliasFor!.text = address;
      aliasFor = null;
    }}
  />
{/if}

{#if scanningWifi}
  <ScanDialog
    title={t('Scan the network\'s code')}
    hint={t('A phone shows it under Wi-Fi, Share. A screenshot of it works too.')}
    onfound={wifiScanned}
    onclose={() => (scanningWifi = false)}
  />
{/if}

{#if pickingSaved}
  <SavedWifiDialog
    onclose={() => (pickingSaved = false)}
    onpick={fillSaved}
  />
{/if}

{#if scanningOtp}
  <ScanDialog
    title={t('Scan the setup code')}
    hint={t('The site shows it where you turn on two-factor sign-in. A screenshot of it works too.')}
    onfound={otpScanned}
    onclose={() => (scanningOtp = false)}
  />
{/if}
