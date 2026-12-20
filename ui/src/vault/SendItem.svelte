<script lang="ts">
  import Btn from '../parts/Btn.svelte';
  import Dialog from '../parts/Dialog.svelte';
  import Field from '../parts/Field.svelte';
  import { pass } from '../engine/pass.svelte';
  import { prefs } from '../engine/prefs.svelte';
  import { copyPlainLine } from '../settings/clipboard';

  // Turkish translations for sending an item.
  // Encryption and one-time transfer operations remain unchanged.

  const TR: Record<string, string> = {
    'Send to a device': 'Cihaza gönder',
    'Sealed item': 'Şifrelenmiş kayıt',
    'Copy': 'Kopyala',
    'Close': 'Kapat',
    'Seal it': 'Şifrele',
    'The other device\'s code': 'Diğer cihazın kodu',

    'Paste this on the other device. It can be opened only there, once.':
      'Bu kodu diğer cihaza yapıştırın. Kayıt yalnızca o cihazda ve bir kez açılabilir.',

    'On the other device, choose Sync and accounts, then Receive an item. It shows a code. Paste the text of that code here. Nothing travels over a network.':
      'Diğer cihazda Eşitleme ve hesaplar bölümünü açın, ardından Öğe al seçeneğini kullanın. Ekranda gösterilen kodu buraya yapıştırın. Ağ üzerinden hiçbir veri gönderilmez.'
  };

  const isTurkish = $derived(prefs.language === 'tr');

  function t(text: string): string {
    return isTurkish ? (TR[text] ?? text) : text;
  }

  let {
    id,
    onclose
  }: {
    id: string;
    onclose: () => void;
  } = $props();

  let code = $state('');
  let sealed = $state<string | null>(null);
  let problem = $state<string | null>(null);

  async function seal() {
    problem = null;

    try {
      const reply = await pass.net<{ text: string }>(
        'share.seal',
        false,
        {
          id,
          text: code.trim()
        }
      );

      sealed = reply.json.text;
    } catch (failure: any) {
      problem = failure.message;
    }
  }
</script>

<Dialog
  title={t('Send to a device')}
  {onclose}
>
  <div class="stack">

    {#if sealed}

      <p class="dim">
        {t('Paste this on the other device. It can be opened only there, once.')}
      </p>

      <Field
        value={sealed}
        multiline
        rows={6}
        mono
        label={t('Sealed item')}
      />

      <div>
        <Btn
          label={t('Copy')}
          icon="content_copy"
          onclick={() =>
            copyPlainLine(
              t('Sealed item'),
              sealed!
            )
          }
        />
      </div>

    {:else}

      <p class="dim">
        {t('On the other device, choose Sync and accounts, then Receive an item. It shows a code. Paste the text of that code here. Nothing travels over a network.')}
      </p>

      <Field
        bind:value={code}
        multiline
        rows={4}
        mono
        placeholder={t('The other device\'s code')}
      />

      {#if problem}
        <p class="danger-text">
          {t(problem)}
        </p>
      {/if}

    {/if}

  </div>

  {#snippet foot()}

    <Btn
      label={t('Close')}
      onclick={onclose}
    />

    {#if !sealed}
      <Btn
        label={t('Seal it')}
        variant="primary"
        disabled={!code.trim()}
        onclick={seal}
      />
    {/if}

  {/snippet}
</Dialog>
