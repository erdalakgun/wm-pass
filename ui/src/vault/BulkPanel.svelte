<script lang="ts">
  import Btn from '../parts/Btn.svelte';
  import { overlays } from '../parts/floating.svelte';
  import { pass } from '../engine/pass.svelte';
  import { prefs } from '../engine/prefs.svelte';
  import Pickers from './Pickers.svelte';
  import { ui } from './ui.svelte';

  // Turkish interface translations.
  // Bulk operation IDs and vault data remain unchanged.

  const TR: Record<string, string> = {
    'selected': 'seçili',
    'Restore': 'Geri yükle',
    'Move to a folder': 'Klasöre taşı',
    'Color': 'Renk',
    'Tags': 'Etiketler',
    'Link together': 'Birbirine bağla',
    'Each one lists the others under Linked':
      'Her kayıt, diğerlerini bağlantılı öğeler altında gösterir.',

    'Remove from favorites': 'Favorilerden çıkar',
    'Add to favorites': 'Favorilere ekle',
    'Unpin': 'Sabitlemeyi kaldır',
    'Pin to the top': 'En üste sabitle',

    'Remove from hidden shelf': 'Gizli raftan çıkar',
    'Put on the hidden shelf': 'Gizli rafa taşı',
    'Out of lists and autofill until you open the shelf':
      'Gizli raf açılana kadar listelerde ve otomatik doldurmada görünmez.',

    'Move to trash': 'Çöp kutusuna taşı',
    'Undo': 'Geri al',

    '1 item moved to the trash.':
      '1 öğe çöp kutusuna taşındı.',

    'Taken off the hidden shelf.':
      'Gizli raftan çıkarıldı.',

    'Moved to the hidden shelf.':
      'Gizli rafa taşındı.',

    'They could not be linked.':
      'Kayıtlar birbirine bağlanamadı.',

    'Linked the two.':
      'İki kayıt birbirine bağlandı.',

    'Hold the modifier key and click rows to add or remove them. Shift-click chooses a range.':
      'Birden fazla kayıt seçmek için Ctrl veya Command tuşunu basılı tutarak kayıtlara tıklayın. Shift ile aralık seçebilirsiniz.'
  };

  const isTurkish = $derived(prefs.language === 'tr');

  function t(text: string): string {
    return isTurkish ? (TR[text] ?? text) : text;
  }

  function selectedText(count: number): string {
    return isTurkish
      ? `${count} öğe seçildi`
      : `${count} selected`;
  }

  function trashText(count: number): string {
    return isTurkish
      ? `${count} öğe çöp kutusuna taşındı.`
      : `${count} items moved to the trash.`;
  }

  function linkedText(count: number): string {
    return isTurkish
      ? `${count} kayıt birbirine bağlandı.`
      : `Linked all ${count}.`;
  }

  let picker = $state<
    null | 'folder' | 'colour' | 'tags'
  >(null);

  const chosen = $derived(
    pass.entries.filter(
      (entry) => ui.multi.includes(entry.id)
    )
  );

  const allFav = $derived(
    chosen.length > 0 &&
    chosen.every((entry) => entry.favourite)
  );

  const allPin = $derived(
    chosen.length > 0 &&
    chosen.every((entry) => entry.pinned)
  );

  const sharedFolder = $derived.by(() => {
    const folders = new Set(
      chosen.map((entry) => entry.folder ?? null)
    );

    return folders.size === 1
      ? [...folders][0]
      : '~mixed';
  });

  const sharedColour = $derived.by(() => {
    const colours = new Set(
      chosen.map((entry) => entry.color ?? null)
    );

    return colours.size === 1
      ? [...colours][0]
      : '~mixed';
  });

  const sharedTags = $derived(
    chosen.length
      ? chosen[0].tags.filter(
          (tag) =>
            chosen.every(
              (entry) => entry.tags.includes(tag)
            )
        )
      : []
  );

  function done() {
    ui.multi = [];
    picker = null;
  }

  async function trash() {
    const ids = [...ui.multi];
    const inTrash = ui.section === 'trash';

    await ui.bulk(
      inTrash ? 'restore' : 'trash',
      {},
      ids
    );

    done();

    if (inTrash) return;

    overlays.toast(
      ids.length === 1
        ? t('1 item moved to the trash.')
        : trashText(ids.length),
      {
        action: t('Undo'),
        run: () =>
          void ui.bulk(
            'restore',
            {},
            ids
          )
      }
    );
  }

  const allHidden = $derived(
    ui.section === 'shelf' ||
    (
      chosen.length > 0 &&
      chosen.every((entry) => entry.hidden)
    )
  );

  async function hide() {
    await ui.bulk(
      'hide',
      { flag: !allHidden }
    );

    done();

    overlays.toast(
      allHidden
        ? t('Taken off the hidden shelf.')
        : t('Moved to the hidden shelf.')
    );
  }

  async function retag(next: string[]) {
    const ids = [...ui.multi];

    for (
      const tag of next.filter(
        (value) => !sharedTags.includes(value)
      )
    ) {
      await ui.bulk(
        'tag_add',
        { tag },
        ids
      );
    }

    for (
      const tag of sharedTags.filter(
        (value) => !next.includes(value)
      )
    ) {
      await ui.bulk(
        'tag_remove',
        { tag },
        ids
      );
    }
  }

  async function linkTogether() {
    const ids = [...ui.multi];

    const before = new Map<
      string,
      string[]
    >();

    try {
      for (const id of ids) {
        before.set(
          id,
          (await pass.detail(id)).links
        );
      }

      for (const [id, have] of before) {
        const next = [
          ...new Set([
            ...have,
            ...ids.filter(
              (other) => other !== id
            )
          ])
        ];

        if (next.length !== have.length) {
          await pass.change(
            'entry.common',
            {
              id,
              links: next
            }
          );
        }
      }
    } catch (failure: any) {
      overlays.toast(
        t(
          failure.message ??
          'They could not be linked.'
        )
      );

      return;
    }

    done();

    overlays.toast(
      ids.length === 2
        ? t('Linked the two.')
        : linkedText(ids.length),
      {
        action: t('Undo'),
        run: () => {
          void (async () => {
            for (const [id, have] of before) {
              await pass.change(
                'entry.common',
                {
                  id,
                  links: have
                }
              );
            }
          })();
        }
      }
    );
  }
</script>

<div
  class="detail-body"
  style="padding-top:40px"
>
  <div class="detail-inner stack">

    <h2 class="page-title">
      {selectedText(ui.multi.length)}
    </h2>

    {#if ui.section === 'trash'}

      <div class="gap wrap">
        <Btn
          label={t('Restore')}
          icon="restore_from_trash"
          onclick={trash}
        />
      </div>

    {:else}

      <div class="gap wrap">

        <Btn
          label={t('Move to a folder')}
          icon="folder"
          onclick={() => (picker = 'folder')}
        />

        <Btn
          label={t('Color')}
          icon="palette"
          onclick={() => (picker = 'colour')}
        />

        <Btn
          label={t('Tags')}
          icon="sell"
          onclick={() => (picker = 'tags')}
        />

        <Btn
          label={t('Link together')}
          icon="link"
          title={t('Each one lists the others under Linked')}
          onclick={linkTogether}
        />

      </div>

      <div class="gap wrap">

        <Btn
          label={allFav
            ? t('Remove from favorites')
            : t('Add to favorites')}
          icon="star"
          onclick={() =>
            ui.bulk(
              'favourite',
              { flag: !allFav }
            )
          }
        />

        <Btn
          label={allPin
            ? t('Unpin')
            : t('Pin to the top')}
          icon="keep"
          onclick={() =>
            ui.bulk(
              'pin',
              { flag: !allPin }
            )
          }
        />

        {#if allHidden}

          <Btn
            label={t('Remove from hidden shelf')}
            icon="visibility_lock"
            onclick={hide}
          />

        {:else}

          <Btn
            label={t('Put on the hidden shelf')}
            icon="visibility_lock"
            title={t('Out of lists and autofill until you open the shelf')}
            onclick={hide}
          />

        {/if}

        <Btn
          label={t('Move to trash')}
          icon="delete"
          variant="danger"
          onclick={trash}
        />

      </div>

    {/if}

    <p class="dim small">
      {t('Hold the modifier key and click rows to add or remove them. Shift-click chooses a range.')}
    </p>

  </div>
</div>

{#if picker === 'folder'}

  <Pickers
    kind="folder"
    current={sharedFolder}
    onclose={() => (picker = null)}
    onpick={(folder) =>
      void ui.bulk(
        'folder',
        { folder }
      ).then(done)
    }
  />

{:else if picker === 'colour'}

  <Pickers
    kind="colour"
    current={sharedColour}
    onclose={() => (picker = null)}
    onpick={(color) =>
      void ui.bulk(
        'color',
        { color }
      ).then(done)
    }
  />

{:else if picker === 'tags'}

  <Pickers
    kind="tags"
    current={sharedTags}
    onclose={() => (picker = null)}
    onpick={(next) =>
      void retag(next)
    }
  />

{/if}
