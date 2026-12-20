<script module lang="ts">
  // Opened by itself once per page, so locking here leads to the door and stays there.
  let triedDesktop = false;
</script>

<script lang="ts">
  import { help } from '../help/help.svelte';
  import Btn from '../parts/Btn.svelte';
  import Dialog from '../parts/Dialog.svelte';
  import Field from '../parts/Field.svelte';
  import PasswordField from '../parts/PasswordField.svelte';
  import Strength from '../parts/Strength.svelte';
  import Shield from './Shield.svelte';
  import JoinSheet from './JoinSheet.svelte';
  import DesktopLinkPage from '../settings/DesktopLinkPage.svelte';
  import { pass, bytesOf, consumeText } from '../engine/pass.svelte';
  import { host } from '../engine/host';
  import { prefs } from '../engine/prefs.svelte';
  import type { NeededFactor, StrengthView } from '../engine/types';
  import { accounts, nothingToUnlock, type AccountRef } from '../settings/accounts.svelte';
  import AddAccount from '../settings/AddAccount.svelte';
  import CopiesDialog from '../settings/CopiesDialog.svelte';
  import PlaceDialog from '../settings/PlaceDialog.svelte';
  import { PLACE_KINDS } from '../settings/placeKinds';
  import { places, type Place } from '../settings/places.svelte';
  import { hardwareTap, hardwareAvailable, yubikeyAvailable } from '../settings/hardware';
  import SecurityKeySlot from '../parts/SecurityKeySlot.svelte';

  // Turkish translations for the vault door.
  // Original English text is preserved as the translation key.
  const TR: Record<string, string> = {
    'Create your vault': 'Kasanızı oluşturun',
    'Your master password encrypts everything on this device. It cannot be reset, so keep a copy somewhere safe.':
      'Ana parolanız bu cihazdaki bütün kasa bilgilerini şifreler. Sıfırlanamaz. Bu nedenle güvenli bir yerde yedeğini saklayın.',
    'What makes a good one?': 'Güçlü parola nasıl olmalı?',
    'Master password': 'Ana parola',
    'Four or five random words work well.': 'Rastgele seçilmiş dört veya beş kelime iyi bir seçenektir.',
    'Time to crack:': 'Tahmini kırılma süresi:',
    'Generate a passphrase': 'Parola ifadesi oluştur',
    'Confirm master password': 'Ana parolayı doğrulayın',
    'Passwords do not match.': 'Parolalar eşleşmiyor.',
    'Creating vault…': 'Kasa oluşturuluyor…',
    'Create vault': 'Kasa oluştur',
    'Use the vault open in WM Pass': 'WM Pass uygulamasındaki açık kasayı kullan',
    'I already have a vault': 'Zaten bir kasam var',
    'Back': 'Geri',

    'Too many attempts. Try again in': 'Çok fazla deneme yapıldı. Yeniden denemek için kalan süre:',
    'Unlocking…': 'Kasa açılıyor…',
    'Enter your password to unlock.': 'Kasayı açmak için parolanızı girin.',
    'This device': 'Bu cihaz',
    'New vault': 'Yeni kasa',
    'This vault also needs its key file.': 'Bu kasayı açmak için anahtar dosyası da gerekiyor.',
    'Choose the key file': 'Anahtar dosyasını seç',
    'Plug in your security key and touch it.': 'Güvenlik anahtarınızı bağlayın ve dokunun.',
    'This vault needs a security key, which this app cannot reach here.':
      'Bu kasa bir güvenlik anahtarı gerektiriyor. Uygulama şu anda bu anahtara erişemiyor.',
    'Try the key again': 'Güvenlik anahtarını yeniden dene',
    'Code from the email': 'E-postadaki kod',
    'Two-factor code': 'İki aşamalı doğrulama kodu',
    'Password, if it has one': 'Varsa parola',
    'Password': 'Parola',
    'Quick unlock': 'Hızlı kilit açma',
    'Unlock': 'Kilidi aç',
    'Key file added': 'Anahtar dosyası eklendi',
    'Add key file': 'Anahtar dosyası ekle',
    'Add another vault or account': 'Başka kasa veya hesap ekle',
    'Help with unlocking': 'Kasa açma yardımı',

    'Existing vault': 'Mevcut kasa',
    'Use the vault in the desktop app': 'Masaüstü uygulamasındaki kasayı kullan',
    'WM Pass on this computer lends this browser its vault':
      'Bu bilgisayardaki WM Pass, kasasını tarayıcıyla paylaşır.',
    'Get it from another device': 'Başka cihazdan aktar',
    'Your phone or another computer sends it over this network':
      'Telefonunuz veya başka bir bilgisayar kasayı bu ağ üzerinden gönderir.',
    'Restore from a file': 'Dosyadan geri yükle',
    'A .wmvault or .wmbackup file, from a backup or another device':
      'Yedekten veya başka cihazdan alınmış .wmvault ya da .wmbackup dosyası',
    'Restore from a backup location': 'Yedekleme konumundan geri yükle',
    'The newest copy kept there, or an older one':
      'Burada saklanan en yeni veya daha eski bir yedek',
    'Open a KeePass file or sign in': 'KeePass dosyası aç veya giriş yap',
    'KeePass, Bitwarden, Vaultwarden or a WM Pass server':
      'KeePass, Bitwarden, Vaultwarden veya WM Pass sunucusu',
    'Recover with emergency shares': 'Acil kurtarma paylarıyla geri yükle',
    'When someone gave you part of their key':
      'Birisi size anahtarının bir bölümünü verdiyse',
    'Close': 'Kapat',

    'Settings, Browser extension': 'Ayarlar, Tarayıcı uzantısı',
    'Let the extension connect': 'Uzantının bağlanmasına izin ver',
    'Connect': 'Bağlan',
    'Done': 'Tamam',

    'Emergency shares': 'Acil kurtarma payları',
    'The kit lists how many shares are needed and the agreed waiting period. WM Pass cannot enforce the wait.':
      'Kurtarma kiti, gereken pay sayısını ve kararlaştırılan bekleme süresini belirtir. WM Pass bu bekleme süresini zorunlu kılamaz.',
    'Vault copy chosen': 'Kasa kopyası seçildi',
    'Choose a copy of the vault': 'Kasa kopyasını seç',
    'Paste the shares, one on each line': 'Her satıra bir kurtarma payı yapıştırın',
    'A new password for it': 'Kasa için yeni parola',
    'Cancel': 'İptal',
    'Opening…': 'Açılıyor…',
    'Open it': 'Kasayı aç',

    'Wrong password.': 'Yanlış parola.',
    'The vault could not be read.': 'Kasa okunamadı.',
    'That code was not accepted.': 'Girilen kod kabul edilmedi.',
    'The server could not be reached.': 'Sunucuya ulaşılamadı.',
    'The server refused the sign-in.': 'Sunucu giriş isteğini reddetti.',
    'That file could not be used.': 'Bu dosya kullanılamadı.',
    'The vault in the WM Pass app is locked. Unlock it there first.':
      'WM Pass uygulamasındaki kasa kilitli. Önce uygulamadan kasayı açın.',
    'Bitwarden has emailed you a code to confirm this device. Enter it with your password.':
      'Bitwarden bu cihazı doğrulamak için e-posta adresinize bir kod gönderdi. Kodu parolanızla birlikte girin.',
    'This account also needs a code from your authenticator.':
      'Bu hesap için doğrulama uygulamanızdan alınan kod da gerekiyor.',
    'Choose a vault file or backup': 'Kasa dosyası veya yedek seç',
    'and more': 've diğerleri'
  };

  const isTurkish = $derived(prefs.language === 'tr');

  function t(text: string): string {
    return isTurkish ? (TR[text] ?? text) : text;
  }

  // Keep original program behavior and security checks.
  let creating = $state(nothingToUnlock());
  let password = $state('');
  let confirm = $state('');
  let message = $state<string | null>(null);
  let busy = $state(false);
  let refused = $state(false);
  let retryAt = $state(pass.retryAt());
  let now = $state(Date.now());
  let strength = $state<StrengthView | null>(null);
  let needed = $state<NeededFactor[] | null>(null);

  let source = $state<AccountRef | null>(
    accounts.takeSignInNext() ??
    (pass.state.kind === 'none' ? accounts.preferred() : null)
  );

  let accountKeyFile = $state<Uint8Array | null>(null);
  let accountSlot = $state<0 | 1 | 2>(0);
  let code = $state('');
  let asksCode = $state(false);
  let emailedCode = $state(false);
  let returning = $state(false);

  let sheet = $state<
    'account' | 'shares' | 'join' | 'link' | 'place' | 'copies' | null
  >(null);

  let fromPlace = $state<Place | null>(null);
  let arrivedFrom = $state<string | null>(null);
  let problem = $state<string | null>(null);
  let shares = $state('');
  let sharesFile = $state<Uint8Array | null>(null);
  let sharesPassword = $state('');

  const remaining = $derived(Math.max(0, retryAt - now));

  let desktopLinked = $state(false);

  $effect(() => {
    const link = host().link;
    if (!link) return;

    const check = async () => {
      const shown = await link.state().catch(() => null);
      desktopLinked = shown?.status === 'ready';

      if (desktopLinked && !triedDesktop) {
        triedDesktop = true;
        void openDesktop(true);
      }
    };

    void check();
    return link.onChange(() => void check());
  });

  async function openDesktop(quietly = false) {
    busy = true;
    message = null;

    try {
      if (!(await pass.openDesktop()) && !quietly) {
        message = 'The vault in the WM Pass app is locked. Unlock it there first.';
      }
    } catch (failure: any) {
      if (!quietly) message = failure.message;
    }

    busy = false;
  }

  let quick = $state(false);

  $effect(() => {
    if (!creating) {
      void pass.quickFiles().then((files) => (quick = files.length > 0));
    }
  });

  async function unlockQuick() {
    busy = true;
    message = null;

    try {
      if (!(await pass.unlockQuick())) quick = false;
    } catch (failure: any) {
      message = failure.message;
      quick = false;
    }

    busy = false;
  }

  $effect(() => {
    if (retryAt <= Date.now()) return;

    const timer = setInterval(() => (now = Date.now()), 250);
    return () => clearInterval(timer);
  });

  function waitText(ms: number) {
    const seconds = Math.max(1, Math.floor(ms / 1000));

    if (isTurkish) {
      return seconds >= 60
        ? `${Math.floor(seconds / 60)} dk ${seconds % 60} sn`
        : `${seconds} sn`;
    }

    return seconds >= 60
      ? `${Math.floor(seconds / 60)} min ${seconds % 60} s`
      : `${seconds} s`;
  }

  let strengthTimer: ReturnType<typeof setTimeout>;

  function rate() {
    clearTimeout(strengthTimer);

    strengthTimer = setTimeout(async () => {
      if (!password) {
        strength = null;
        return;
      }

      const bytes = bytesOf(password);

      strength = await pass.view<StrengthView>(
        'strength.assess',
        { context: [] },
        { secret: bytes }
      );

      bytes.fill(0);
    }, 120);
  }

  const canCreate = $derived(
    password.length > 0 &&
    password === confirm &&
    (strength?.score ?? 0) >= 3 &&
    !busy
  );

  async function create() {
    if (!canCreate) return;

    busy = true;
    message = null;

    const bytes = bytesOf(password);

    try {
      await pass.create('Personal', bytes);
      password = '';
      confirm = '';
    } catch (failure: any) {
      message = failure.message;
    } finally {
      bytes.fill(0);
      busy = false;
    }
  }

  async function suggest() {
    const reply = await pass.engine('gen.generate', {
      Passphrase: {
        words: 5,
        separator: '-',
        capitalize: false,
        include_digit: false
      }
    });

    password = consumeText(reply.secret);
    confirm = '';
    rate();
  }

  function refuse(text: string) {
    message = text;
    refused = true;
    setTimeout(() => (refused = false), 400);
  }

  const keyFileOnly = $derived(
    source?.kind === 'kdbx' &&
    (accountKeyFile !== null || accountSlot !== 0)
  );

  async function submitAccount(ref: AccountRef) {
    if (busy || (!password && !keyFileOnly) || remaining > 0) return;

    busy = true;
    message = null;

    const bytes = bytesOf(password);

    try {
      await accounts.open(ref, bytes, {
        keyFile: accountKeyFile,
        slot: accountSlot,
        code: code.trim() || null,
        deviceCode: emailedCode
      });

      password = '';
    } catch (failure: any) {
      if (
        failure.code === 'two_factor' ||
        failure.code === 'new_device'
      ) {
        asksCode = true;
        emailedCode = failure.code === 'new_device';
        code = '';

        message = emailedCode
          ? 'Bitwarden has emailed you a code to confirm this device. Enter it with your password.'
          : 'This account also needs a code from your authenticator.';
      } else if (failure.code === 'bad_code') {
        message = 'That code was not accepted.';
      } else if (failure.code === 'network') {
        message = 'The server could not be reached.';
      } else if (failure.code === 'bitwarden') {
        message = failure.message ?? 'The server refused the sign-in.';
      } else {
        refuse(failure.message ?? 'Wrong password.');
        retryAt = await pass.noteWrongAccountPassword();
        now = Date.now();
      }
    } finally {
      bytes.fill(0);
      busy = false;
    }
  }

  async function submit(
    factors: { kind: string; bytes: Uint8Array }[] = []
  ) {
    if (source) return submitAccount(source);
    if (busy || !password || remaining > 0) return;

    busy = true;
    message = null;

    const bytes = bytesOf(password);

    try {
      const outcome = await pass.unlock(bytes, factors);

      switch (outcome.kind) {
        case 'opened':
          password = '';
          needed = null;
          break;

        case 'wrong':
          refuse('Wrong password.');
          retryAt = outcome.retryAtMs;
          now = Date.now();
          break;

        case 'waiting':
          retryAt = outcome.retryAtMs;
          now = Date.now();
          break;

        case 'needs_factor':
          needed = outcome.factors;
          void tapHardware();
          break;

        case 'hard_locked':
          password = '';
          refuse('Wrong password.');
          retryAt = pass.retryAt();
          now = Date.now();
          break;
      }
    } catch (failure: any) {
      message = failure.message ?? 'The vault could not be read.';
    } finally {
      bytes.fill(0);
      factors.forEach((f) => f.bytes.fill(0));
      busy = false;
    }
  }

  async function tapHardware() {
    const hardware =
      needed?.filter((f) => f.kind !== 'key_file') ?? [];

    if (hardware.length === 0 || !hardwareAvailable()) return;

    for (const factor of hardware) {
      try {
        const output = await hardwareTap(factor);

        await submit([
          { kind: factor.kind, bytes: output }
        ]);

        return;
      } catch (failure: any) {
        message = failure.message;
      }
    }
  }

  async function chooseKeyFile() {
    const file = await host().pickFile(t('Choose the key file'));

    if (file) {
      await submit([
        { kind: 'key_file', bytes: file.bytes }
      ]);
    }
  }

  async function restoreFile() {
    problem = null;

    const file = await host().pickFile(
      t('Choose a vault file or backup'),
      ['wmvault', 'wmbackup']
    );

    if (!file) return;

    try {
      await pass.restore(file.bytes);
      creating = false;
      returning = false;
    } catch (failure: any) {
      problem = failure.message ?? 'That file could not be used.';
    }
  }

  function placeKindsText() {
    const offered = new Set(host().places?.kinds ?? []);

    const names = PLACE_KINDS
      .filter((k) => offered.has(k.id))
      .map((k) => k.name);

    return names.length > 4
      ? `${names.slice(0, 4).join(', ')} ${t('and more')}`
      : names.join(', ');
  }

  function openPlace(place: Place) {
    returning = false;
    fromPlace = place;
    sheet = 'copies';
  }

  async function restorePlaceCopy(bytes: Uint8Array) {
    await pass.restore(bytes);
    sheet = null;
    fromPlace = null;
    creating = false;
  }

  async function recover() {
    if (!sharesFile) return;

    busy = true;

    const secret = bytesOf(sharesPassword);

    try {
      await pass.recover(
        sharesFile,
        shares
          .split('\n')
          .map((s) => s.trim())
          .filter(Boolean),
        secret
      );

      sheet = null;
    } catch (failure: any) {
      problem = failure.message;
    } finally {
      secret.fill(0);
      busy = false;
    }
  }
</script>

<div class="door">
  {#if creating}
    <form
      class="door-card"
      onsubmit={(e) => {
        e.preventDefault();
        void create();
      }}
    >
      <Shield size={52} />

      <h1>{t('Create your vault')}</h1>

      <p class="dim">
        {t('Your master password encrypts everything on this device. It cannot be reset, so keep a copy somewhere safe.')}

        <button
          type="button"
          class="link"
          onclick={() => help.open('concept.master_password')}
        >
          {t('What makes a good one?')}
        </button>
      </p>

      <div style="height:6px"></div>

      <PasswordField
        bind:value={password}
        placeholder={t('Master password')}
        autofocus
        disabled={busy}
        oninput={rate}
      />

      <Strength
        score={strength?.score ?? 0}
        active={password.length > 0}
      />

      <p class="dim small">
        {#if !password}
          {t('Four or five random words work well.')}
        {:else if strength?.warning}
          {t(strength.warning)}
        {:else if strength}
          {t('Time to crack:')} {strength.crack_slow_hash}
        {/if}
      </p>

      <div>
        <Btn
          label={t('Generate a passphrase')}
          variant="quiet"
          onclick={suggest}
          disabled={busy}
        />
      </div>

      <PasswordField
        bind:value={confirm}
        placeholder={t('Confirm master password')}
        disabled={busy}
        error={!!confirm && confirm !== password}
        onenter={create}
      />

      {#if confirm && confirm !== password}
        <p class="danger-text small">
          {t('Passwords do not match.')}
        </p>
      {/if}

      {#if message}
        <p class="danger-text small">
          {t(message)}
        </p>
      {/if}

      <Btn
        label={busy ? t('Creating vault…') : t('Create vault')}
        variant="primary"
        wide
        disabled={!canCreate}
        type="submit"
      />

      {#if desktopLinked}
        <Btn
          label={t('Use the vault open in WM Pass')}
          icon="computer"
          wide
          onclick={() => openDesktop()}
          disabled={busy}
        />
      {/if}

      <Btn
        label={t('I already have a vault')}
        variant="quiet"
        wide
        onclick={() => (returning = true)}
      />

      {#if !nothingToUnlock()}
        <Btn
          label={t('Back')}
          variant="quiet"
          wide
          onclick={() => (creating = false)}
        />
      {/if}
    </form>
  {:else}
    <form
      class="door-card"
      onsubmit={(e) => {
        e.preventDefault();
        void submit();
      }}
    >
      <div class:shake={refused}>
        <Shield size={52} {refused} />
      </div>

      <h1>{source?.label ?? 'WM Pass'}</h1>

      <p
        class:dim={remaining === 0}
        class:danger-text={remaining > 0}
      >
        {#if remaining > 0}
          {t('Too many attempts. Try again in')}
          {waitText(remaining)}.
        {:else if busy}
          {t('Unlocking…')}
        {:else}
          {t('Enter your password to unlock.')}
        {/if}
      </p>

      <div style="height:6px"></div>

      {#if accounts.list.length > 0}
        <div class="gap wrap">
          {#if pass.state.kind !== 'none'}
            <button
              type="button"
              class="chip"
              aria-pressed={source === null}
              onclick={() => {
                source = null;
                message = null;
                needed = null;
              }}
            >
              {t('This device')}
            </button>
          {:else}
            <button
              type="button"
              class="chip"
              onclick={() => (creating = true)}
            >
              {t('New vault')}
            </button>
          {/if}

          {#each accounts.list as account}
            <button
              type="button"
              class="chip"
              aria-pressed={source?.id === account.id}
              onclick={() => {
                source = account;
                message = null;
                needed = null;
                asksCode = false;
                accountKeyFile = null;
                accountSlot = 0;
              }}
            >
              {account.label}
            </button>
          {/each}
        </div>
      {/if}

      {#if needed?.some((f) => f.kind === 'key_file')}
        <p class="dim">
          {t('This vault also needs its key file.')}
        </p>

        <Btn
          label={t('Choose the key file')}
          icon="key"
          wide
          onclick={chooseKeyFile}
          disabled={busy}
        />
      {/if}

      {#if needed?.some((f) => f.kind !== 'key_file')}
        <p class="dim">
          {hardwareAvailable()
            ? t('Plug in your security key and touch it.')
            : t('This vault needs a security key, which this app cannot reach here.')}
        </p>

        {#if hardwareAvailable()}
          <Btn
            label={t('Try the key again')}
            icon="security_key"
            wide
            onclick={tapHardware}
            disabled={busy}
          />
        {/if}
      {/if}

      {#if asksCode}
        <Field
          bind:value={code}
          placeholder={emailedCode
            ? t('Code from the email')
            : t('Two-factor code')}
          mono
        />
      {/if}

      <PasswordField
        bind:value={password}
        placeholder={source
          ? (keyFileOnly
              ? t('Password, if it has one')
              : t('Password'))
          : t('Master password')}
        autofocus
        disabled={remaining > 0 || busy}
        error={message !== null}
        onenter={() => submit()}
      />

      {#if message}
        <p class="danger-text small">
          {t(message)}
        </p>
      {/if}

      {#if arrivedFrom && !message}
        <p class="dim small">
          {#if isTurkish}
            Kasanız {arrivedFrom} cihazından aktarıldı.
            Ana parolanızla açın.
            İki cihaz eşleştirildiği için bu ağ üzerinden eşitlenebilir.
          {:else}
            Your vault came from {arrivedFrom}.
            Unlock it with its master password.
            The two are paired, so they can sync on this network.
          {/if}
        </p>
      {/if}

      {#if quick}
        <Btn
          label={host().quick?.title ?? t('Quick unlock')}
          wide
          onclick={unlockQuick}
          disabled={busy}
        />
      {/if}

      <Btn
        label={busy ? t('Unlocking…') : t('Unlock')}
        variant="primary"
        wide
        type="submit"
        disabled={(!password && !keyFileOnly) || remaining > 0 || busy}
      />

      {#if desktopLinked}
        <Btn
          label={t('Use the vault open in WM Pass')}
          icon="computer"
          wide
          onclick={() => openDesktop()}
          disabled={busy}
        />
      {/if}

      {#if source?.kind === 'kdbx'}
        <Btn
          label={accountKeyFile
            ? t('Key file added')
            : t('Add key file')}
          variant="quiet"
          wide
          onclick={async () => {
            const file = await host().pickFile(
              t('Choose the key file')
            );

            if (file) accountKeyFile = file.bytes;
          }}
        />

        {#if yubikeyAvailable()}
          <SecurityKeySlot bind:slot={accountSlot} />
        {/if}
      {/if}

      <Btn
        label={t('Add another vault or account')}
        variant="quiet"
        wide
        onclick={() => (returning = true)}
      />

      <p class="small" style="text-align:center">
        <button
          type="button"
          class="link"
          onclick={() => help.open('screen.door')}
        >
          {t('Help with unlocking')}
        </button>
      </p>
    </form>
  {/if}
</div>

{#if returning}
  <Dialog
    title={t('Existing vault')}
    onclose={() => (returning = false)}
  >
    <div class="stack">
      {#if host().link}
        <button
          type="button"
          class="set-row"
          onclick={() => {
            returning = false;
            sheet = 'link';
          }}
        >
          <span class="text">
            {t('Use the vault in the desktop app')}
            <span class="sub" style="display:block">
              {t('WM Pass on this computer lends this browser its vault')}
            </span>
          </span>
        </button>
      {/if}

      {#if host().lan}
        <button
          type="button"
          class="set-row"
          onclick={() => {
            returning = false;
            sheet = 'join';
          }}
        >
          <span class="text">
            {t('Get it from another device')}
            <span class="sub" style="display:block">
              {t('Your phone or another computer sends it over this network')}
            </span>
          </span>
        </button>
      {/if}

      <button
        type="button"
        class="set-row"
        onclick={restoreFile}
      >
        <span class="text">
          {t('Restore from a file')}
          <span class="sub" style="display:block">
            {t('A .wmvault or .wmbackup file, from a backup or another device')}
          </span>
        </span>
      </button>

      {#if host().places}
        {#each places.list as place (place.id)}
          <button
            type="button"
            class="set-row"
            onclick={() => openPlace(place)}
          >
            <span class="text">
              {isTurkish
                ? `${place.label} konumundan geri yükle`
                : `Restore from ${place.label}`}

              <span class="sub" style="display:block">
                {t('The newest copy kept there, or an older one')}
              </span>
            </span>
          </button>
        {/each}

        <button
          type="button"
          class="set-row"
          onclick={() => {
            returning = false;
            sheet = 'place';
          }}
        >
          <span class="text">
            {t('Restore from a backup location')}
            <span class="sub" style="display:block">
              {placeKindsText()}
            </span>
          </span>
        </button>
      {/if}

      <button
        type="button"
        class="set-row"
        onclick={() => {
          returning = false;
          sheet = 'account';
        }}
      >
        <span class="text">
          {t('Open a KeePass file or sign in')}
          <span class="sub" style="display:block">
            {t('KeePass, Bitwarden, Vaultwarden or a WM Pass server')}
          </span>
        </span>
      </button>

      <button
        type="button"
        class="set-row"
        onclick={() => {
          returning = false;
          sheet = 'shares';
        }}
      >
        <span class="text">
          {t('Recover with emergency shares')}
          <span class="sub" style="display:block">
            {t('When someone gave you part of their key')}
          </span>
        </span>
      </button>

      {#if problem}
        <p class="danger-text">{t(problem)}</p>
      {/if}
    </div>

    {#snippet foot()}
      <Btn
        label={t('Close')}
        onclick={() => (returning = false)}
      />
    {/snippet}
  </Dialog>
{/if}

{#if sheet === 'link'}
  <Dialog
    title={t('Use the vault in the desktop app')}
    onclose={() => (sheet = null)}
  >
    <p class="dim" style="padding-bottom:10px">
      {#if isTurkish}
        Tarayıcı diğer cihazlarınıza doğrudan erişemez.
        Bu nedenle bilgisayarınızdaki WM Pass uygulaması,
        açık kasasını tarayıcıyla paylaşır.

        Uygulamada
        <strong>Ayarlar, Tarayıcı uzantısı</strong>
        bölümünü açın.

        <strong>Uzantının bağlanmasına izin ver</strong>
        seçeneğini etkinleştirin.

        Ardından burada
        <strong>Bağlan</strong>
        seçeneğini kullanın.

        Kasayı önce bu bilgisayara aktarmak için uygulamadaki
        <strong>Başka cihazdan aktar</strong>
        seçeneğini kullanın.
      {:else}
        A browser cannot reach your other devices itself,
        so the WM Pass app on this computer lends it the vault it has open.
        In the app, open
        <strong>Settings, Browser extension</strong>
        and turn on
        <strong>Let the extension connect</strong>,
        then choose
        <strong>Connect</strong>
        here.
        To get the vault onto this computer first, use
        <strong>Get it from another device</strong>
        in the app.
      {/if}
    </p>

    <DesktopLinkPage />

    {#snippet foot()}
      <Btn
        label={t('Done')}
        onclick={() => {
          sheet = null;
          if (desktopLinked) void openDesktop();
        }}
      />
    {/snippet}
  </Dialog>
{/if}

{#if sheet === 'join'}
  <JoinSheet
    onclose={() => (sheet = null)}
    ondone={(from) => {
      sheet = null;
      creating = false;
      arrivedFrom = from;
    }}
  />
{/if}

{#if sheet === 'account'}
  <AddAccount
    onclose={() => (sheet = null)}
    onadded={(ref) => {
      creating = false;
      source = ref;
      password = '';
      message = null;
      needed = null;
      asksCode = false;
      accountKeyFile = null;
      accountSlot = 0;
    }}
  />
{/if}

{#if sheet === 'place'}
  <PlaceDialog
    onclose={() => {
      if (sheet === 'place') sheet = null;
    }}
    onsaved={(place) => {
      fromPlace = place;
      sheet = 'copies';
    }}
  />
{/if}

{#if sheet === 'copies' && fromPlace}
  <CopiesDialog
    place={fromPlace}
    onclose={() => {
      sheet = null;
      fromPlace = null;
    }}
    onchoose={restorePlaceCopy}
  />
{/if}

{#if sheet === 'shares'}
  <Dialog
    title={t('Emergency shares')}
    onclose={() => (sheet = null)}
  >
    <div class="stack">
      <p class="dim">
        {t('The kit lists how many shares are needed and the agreed waiting period. WM Pass cannot enforce the wait.')}
      </p>

      <Btn
        label={sharesFile
          ? t('Vault copy chosen')
          : t('Choose a copy of the vault')}
        icon="folder"
        wide
        onclick={async () => {
          const file = await host().pickFile(
            t('Choose a copy of the vault')
          );

          if (file) sharesFile = file.bytes;
        }}
      />

      <Field
        bind:value={shares}
        multiline
        rows={5}
        mono
        placeholder={t('Paste the shares, one on each line')}
      />

      <PasswordField
        bind:value={sharesPassword}
        placeholder={t('A new password for it')}
      />

      {#if problem}
        <p class="danger-text">
          {t(problem)}
        </p>
      {/if}
    </div>

    {#snippet foot()}
      <Btn
        label={t('Cancel')}
        onclick={() => (sheet = null)}
      />

      <Btn
        label={busy ? t('Opening…') : t('Open it')}
        variant="primary"
        disabled={busy || !sharesFile || !shares.trim() || !sharesPassword}
        onclick={recover}
      />
    {/snippet}
  </Dialog>
{/if}
