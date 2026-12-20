<script lang="ts">
  import HelpButton from '../help/HelpButton.svelte';
  import Btn from '../parts/Btn.svelte';
  import { pass } from '../engine/pass.svelte';
  import { host } from '../engine/host';
  import { prefs } from '../engine/prefs.svelte';
  import type { PresetView } from '../engine/types';
  import { overlays } from '../parts/floating.svelte';
  import { GenState } from './gen.svelte';
  import GenControls from './GenControls.svelte';
  import GenValue from './GenValue.svelte';
  import { ui } from './ui.svelte';

  // Turkish interface translations.
  // Password generation and clipboard security remain unchanged.

  const TR: Record<string, string> = {
    'Generator': 'Parola oluşturucu',
    'the generator': 'parola oluşturucu',
    'Copy': 'Kopyala',
    'Save as login': 'Giriş bilgisi olarak kaydet',
    'Presets': 'Hazır ayarlar',
    'Password copied.': 'Parola kopyalandı.'
  };

  const isTurkish = $derived(prefs.language === 'tr');

  function t(text: string): string {
    return isTurkish ? (TR[text] ?? text) : text;
  }

  const gen = new GenState();

  let presets = $state<PresetView[]>([]);

  $effect(() => {
    void gen.roll();

    void pass.presets().then(
      (list) => (presets = list)
    );
  });

  async function copy() {
    await host().copyText(
      gen.value,
      true,
      prefs.v.clipboard_seconds
    );

    const seconds = prefs.v.clipboard_seconds;

    if (isTurkish) {
      overlays.toast(
        seconds > 0
          ? `Parola kopyalandı. ${seconds} saniye sonra panodan silinecek.`
          : 'Parola kopyalandı.'
      );
    } else {
      overlays.toast(
        seconds > 0
          ? `Password copied. Clears in ${seconds} seconds.`
          : 'Password copied.'
      );
    }
  }
</script>

<div class="settings-pane scroll">
  <div
    class="settings-inner stack"
    style="gap:14px"
  >

    <div class="page-title-row">
      <h1 class="page-title">
        {t('Generator')}
      </h1>

      <HelpButton
        id="screen.generator"
        title={t('the generator')}
      />
    </div>

    <div data-help-anchor="generator.value">
      <GenValue state={gen} />
    </div>

    <div class="gap">
      <Btn
        label={t('Copy')}
        variant="primary"
        icon="content_copy"
        onclick={copy}
      />

      <span
        data-help-anchor="generator.save"
        style="display:flex"
      >
        <Btn
          label={t('Save as login')}
          icon="add"
          onclick={() =>
            ui.add(
              'login',
              {
                presetPassword: gen.value
              }
            )
          }
        />
      </span>
    </div>

    <GenControls state={gen} />

    {#if presets.length}
      <div class="form-row">
        <span class="label">
          {t('Presets')}
        </span>

        <span class="gap wrap">
          {#each presets as preset (preset.name)}
            <button
              type="button"
              class="chip"
              onclick={() => {
                gen.apply(preset);
                void gen.roll();
              }}
            >
              {preset.name}
            </button>
          {/each}
        </span>
      </div>
    {/if}

  </div>
</div>
