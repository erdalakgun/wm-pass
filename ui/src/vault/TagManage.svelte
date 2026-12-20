<script lang="ts">
  import Btn from '../parts/Btn.svelte';
  import Dialog from '../parts/Dialog.svelte';
  import Field from '../parts/Field.svelte';
  import Icon from '../parts/Icon.svelte';
  import { prefs } from '../engine/prefs.svelte';
  import {
    GLYPH_CHOICES,
    TAG_GLYPHS,
    glyphName,
    tagAutomatic
  } from '../engine/glyphs';
  import { tags } from '../engine/tags.svelte';
  import { overlays } from '../parts/floating.svelte';

  // Turkish translations for tag management.
  // Tag names and internal identifiers remain unchanged.

  const TR: Record<string, string> = {
    'Name': 'Ad',
    'Rename': 'Yeniden adlandır',
    'Icon': 'Simge',
    'Automatic': 'Otomatik',
    'Delete tag': 'Etiketi sil',
    'Delete from every item': 'Bütün kayıtlardan sil',
    'Done': 'Tamam',

    'It comes off every item that has it. The items stay.':
      'Bu etiket bulunduğu bütün kayıtlardan kaldırılır. Kayıtların kendisi silinmez.'
  };

  const isTurkish = $derived(prefs.language === 'tr');

  function t(text: string): string {
    return isTurkish ? (TR[text] ?? text) : text;
  }

  function holdersText(count: number): string {
    if (isTurkish) {
      return count === 1
        ? '1 kayıtta kullanılıyor.'
        : `${count} kayıtta kullanılıyor.`;
    }

    return count === 1
      ? 'On 1 item.'
      : `On ${count} items.`;
  }

  let {
    tag,
    onclose
  }: {
    tag: string;
    onclose: () => void;
  } = $props();

  // svelte-ignore state_referenced_locally
  let name = $state(tag);

  let busy = $state(false);
  let error = $state<string | null>(null);

  const holders = $derived(
    tags.holders(tag).length
  );

  const renamed = $derived(
    name.trim()
  );

  const picked = $derived(
    tags.icons[tag] ?? null
  );

  async function run(
    work: () => Promise<void>
  ) {
    busy = true;
    error = null;

    try {
      await work();
      onclose();
    } catch (failure: any) {
      error = failure.message;
    } finally {
      busy = false;
    }
  }

  function rename() {
    if (
      !renamed ||
      renamed === tag ||
      busy
    ) {
      return;
    }

    void run(
      () => tags.rename(tag, renamed)
    );
  }

  async function remove() {
    const yes = await overlays.ask({
      title: isTurkish
        ? `“${tag}” etiketi silinsin mi?`
        : `Delete “${tag}”?`,

      body: t(
        'It comes off every item that has it. The items stay.'
      ),

      action: t('Delete tag'),
      danger: true
    });

    if (yes) {
      void run(
        () => tags.remove(tag)
      );
    }
  }
</script>

<Dialog
  title={tag}
  {onclose}
>
  <div class="stack">

    <p class="dim">
      {holdersText(holders)}
    </p>

    <div class="gap">
      <div class="grow">
        <Field
          bind:value={name}
          label={t('Name')}
          placeholder={t('Name')}
          onenter={rename}
        />
      </div>

      <Btn
        label={t('Rename')}
        disabled={!renamed || renamed === tag || busy}
        onclick={rename}
      />
    </div>

    <div>
      <p
        class="dim small"
        style="padding-bottom:6px"
      >
        {t('Icon')}
      </p>

      <div
        class="gap wrap"
        style="gap:6px"
      >
        {#each [null, ...TAG_GLYPHS] as id (id ?? 'automatic')}

          {@const glyph =
            id === null
              ? tagAutomatic(tag)
              : GLYPH_CHOICES[id]
          }

          {@const label =
            id === null
              ? t('Automatic')
              : glyphName(id)
          }

          <button
            type="button"
            class="icon-btn"
            class:on={picked === id}
            title={label}
            aria-label={label}
            aria-pressed={picked === id}
            style="width:36px;height:36px;border-radius:50%;background:var(--s1)"
            onclick={() =>
              void tags.setIcon(tag, id)
            }
          >
            <Icon name={glyph} />
          </button>

        {/each}
      </div>
    </div>

    {#if error}
      <p class="danger-text small">
        {t(error)}
      </p>
    {/if}

  </div>

  {#snippet foot()}

    <Btn
      label={t('Delete from every item')}
      icon="delete"
      variant="danger"
      disabled={busy}
      onclick={remove}
    />

    <span class="grow"></span>

    <Btn
      label={t('Done')}
      onclick={onclose}
    />

  {/snippet}
</Dialog>
