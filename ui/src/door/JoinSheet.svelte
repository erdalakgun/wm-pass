<script lang="ts">
  import Btn from '../parts/Btn.svelte';
  import Dialog from '../parts/Dialog.svelte';
  import Field from '../parts/Field.svelte';
  import Qr from '../parts/Qr.svelte';
  import { host } from '../engine/host';
  import { pass } from '../engine/pass.svelte';
  import { prefs } from '../engine/prefs.svelte';
  import { lan, type JoinReply } from '../settings/lan.svelte';

  // A device with no vault yet waits here for one that has it.
  // The vault is transferred encrypted and opens only with its master password.

  let {
    onclose,
    ondone
  }: {
    onclose: () => void;
    ondone: (from: string) => void;
  } = $props();

  type Phase = 'starting' | 'showing' | 'compare' | 'receiving';

  let phase = $state<Phase>('starting');
  let qrText = $state('');
  let code = $state('');
  let from = $state('');
  let problem = $state<string | null>(null);

  const name = pass.freshVaultName();

  let blobDir = '';
  let finished = false;

  // ---- LANGUAGE SUPPORT ----

  const isTurkish = $derived(prefs.language === 'tr');

  const TR: Record<string, string> = {
    'Get it from another device':
      'Başka cihazdan kasa aktar',

    'Try again':
      'Yeniden dene',

    'Getting ready…':
      'Hazırlanıyor…',

    'That did not work.':
      'İşlem başarısız oldu.',

    'Stopped. Nothing was sent.':
      'İşlem durduruldu. Hiçbir veri gönderilmedi.',

    'Settings, Sync and accounts':
      'Ayarlar, Eşitleme ve hesaplar',

    'Add a new device':
      'Yeni cihaz ekle',

    'Find it on this network':
      'Bu ağda bul',

    'Paste its code':
      'Kodunu yapıştır',

    'Code to paste':
      'Yapıştırılacak kod',

    'Do both screens show this?':
      'Her iki ekranda da aynı kod mu görünüyor?',

    'They differ':
      'Kodlar farklı',

    'They match':
      'Kodlar eşleşiyor',

    'Receiving the vault…':
      'Kasa alınıyor…',

    'Cancel':
      'İptal'
  };

  function t(text: string): string {
    return isTurkish ? (TR[text] ?? text) : text;
  }

  // ---- ORIGINAL CONNECTION LOGIC ----

  $effect(() => {
    void start();

    return () => {
      if (!finished) void lan.stop();
    };
  });

  async function start() {
    problem = null;
    phase = 'starting';

    try {
      await lan.load();

      blobDir = await host().lan!.blobDir(
        pass.blobFolderFor(name)
      );

      qrText = await lan.joinListen(
        await host().lan!.localAddress()
      );

      phase = 'showing';

      await arrived(
        await lan.joinWait(blobDir)
      );
    } catch (failure: any) {
      if (failure?.code !== 'cancelled') {
        problem = failure?.message ?? 'That did not work.';
      }
    }
  }

  async function arrived(reply: JoinReply) {
    if (!reply.done) {
      code = reply.code;
      from = reply.peer.name;
      phase = 'compare';
      return;
    }

    phase = 'receiving';

    await pass.adoptFile(reply.file, name);

    await lan.addPeer({
      key: reply.peer.key,
      name: reply.peer.name
    });

    finished = true;

    await lan.stop();

    ondone(reply.peer.name);
  }

  async function answer(accepted: boolean) {
    phase = 'receiving';

    try {
      const reply = await lan.joinFinish(
        accepted,
        blobDir
      );

      await arrived(reply);
    } catch (failure: any) {
      problem = accepted
        ? (failure?.message ?? 'That did not work.')
        : 'Stopped. Nothing was sent.';
    }
  }

  function again() {
    void lan.stop().then(start);
  }
</script>

<Dialog
  title={t('Get it from another device')}
  onclose={onclose}
>
  <div class="stack">

    {#if problem}

      <p class="danger-text">
        {t(problem)}
      </p>

      <div>
        <Btn
          label={t('Try again')}
          variant="primary"
          onclick={again}
        />
      </div>

    {:else if phase === 'starting'}

      <p class="dim">
        {t('Getting ready…')}
      </p>

    {:else if phase === 'showing'}

      <p>
        {#if isTurkish}
          Kasanızın bulunduğu cihazda
          <strong>Ayarlar, Eşitleme ve hesaplar</strong>
          bölümünü açın ve
          <strong>Yeni cihaz ekle</strong>
          seçeneğini kullanın.
        {:else}
          On the device that has your vault, open
          <strong>Settings, Sync and accounts</strong>
          and choose
          <strong>Add a new device</strong>.
        {/if}
      </p>

      {#if qrText}

        <div
          style="display:flex;justify-content:center"
        >
          <Qr text={qrText} />
        </div>

        <p class="dim">
          {#if isTurkish}
            Diğer cihazda bu QR kodunu telefonla tarayın.

            Alternatif olarak
            <strong>Bu ağda bul</strong>
            seçeneğini kullanıp altı haneli kodu karşılaştırın.

            Ya da
            <strong>Kodunu yapıştır</strong>
            seçeneğini kullanarak aşağıdaki kodu yapıştırın:
          {:else}
            There, scan this code with a phone,
            or choose
            <strong>Find it on this network</strong>
            and compare six digits,
            or choose
            <strong>Paste its code</strong>
            and paste this:
          {/if}
        </p>

        <Field
          value={qrText}
          mono
          label={t('Code to paste')}
        />

      {:else}

        <p class="dim">
          {#if isTurkish}
            Bu bilgisayarın QR kodunda gösterilebilecek
            bir ağ adresi bulunmuyor.

            Diğer cihazda
            <strong>Bu ağda bul</strong>
            seçeneğini kullanın.

            Ardından iki ekrandaki altı haneli kodu karşılaştırın.
          {:else}
            This computer has no network address to show in a code.
            There, choose
            <strong>Find it on this network</strong>,
            then compare six digits on both screens.
          {/if}
        </p>

      {/if}

      <p class="dim small">
        {#if isTurkish}
          Her iki cihazın da aynı ağa bağlı olması gerekir.

          Kasa şifreli olarak aktarılır ve yalnızca
          ana parolasıyla açılabilir.
        {:else}
          Both devices need to be on the same network.
          The vault arrives encrypted and opens only
          with its master password.
        {/if}
      </p>

    {:else if phase === 'compare'}

      <p class="dim">
        {t('Do both screens show this?')}
      </p>

      <p
        class="mono"
        style="font-size:36px;font-weight:600;line-height:1.2"
      >
        {code}
      </p>

      <p class="dim">
        {from}
      </p>

      <div class="gap">

        <Btn
          label={t('They differ')}
          variant="danger"
          onclick={() => answer(false)}
        />

        <Btn
          label={t('They match')}
          variant="primary"
          onclick={() => answer(true)}
        />

      </div>

    {:else}

      <p class="dim">
        {t('Receiving the vault…')}
      </p>

    {/if}

  </div>

  {#snippet foot()}

    <Btn
      label={t('Cancel')}
      onclick={onclose}
    />

  {/snippet}

</Dialog>
