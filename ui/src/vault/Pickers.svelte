<script lang="ts" module>
  export type PickerKind =
    | 'folder'
    | 'tags'
    | 'colour'
    | 'icon'
    | 'reminder'
    | 'destruct'
    | 'link';
</script>

<script lang="ts">
  import Btn from '../parts/Btn.svelte';
  import Dialog from '../parts/Dialog.svelte';
  import Field from '../parts/Field.svelte';
  import Icon from '../parts/Icon.svelte';
  import TagChip from '../parts/TagChip.svelte';
  import Tile from '../parts/Tile.svelte';
  import { brands } from '../engine/brands.svelte';
  import { GLYPH_CHOICES, kindIcon, oklch } from '../engine/face';
  import { glyphName } from '../engine/glyphs';
  import { tags as tagStore } from '../engine/tags.svelte';
  import { prefs } from '../engine/prefs.svelte';
  import { ui } from './ui.svelte';
  import { pass } from '../engine/pass.svelte';
  import type { Detail } from '../engine/types';

  // Turkish interface translations.
  // Internal picker IDs and vault operations remain unchanged.

  const TR: Record<string, string> = {
    'Move to': 'Klasöre taşı',
    'Tags': 'Etiketler',
    'Color': 'Renk',
    'Icon': 'Simge',
    'Remind me to change it': 'Değiştirmeyi hatırlat',
    'Destroy itself': 'Otomatik sil',
    'Link to': 'Öğeye bağla',

    'No folder': 'Klasör yok',
    'New folder': 'Yeni klasör',
    'New tag': 'Yeni etiket',
    'Add': 'Ekle',
    'Done': 'Tamam',

    'Suggested': 'Önerilenler',
    'Click to add or take off. Right-click one to rename or delete it.':
      'Eklemek veya kaldırmak için dokunun. Yeniden adlandırmak veya silmek için sağ tıklayın.',

    'Use the site\'s own color': 'Sitenin kendi rengini kullan',
    'Automatic': 'Otomatik',
    'The site\'s own mark when it is known, or a letter':
      'Biliniyorsa sitenin kendi simgesi, değilse bir harf',
    'Symbols': 'Simgeler',
    'Brands': 'Markalar',

    'Hover over an icon to see its name. The brand marks come from Simple Icons (CC0) and belong to their owners.':
      'Adını görmek için simgenin üzerine gelin. Marka simgeleri Simple Icons (CC0) kaynağından alınmıştır ve sahiplerine aittir.',

    'Never': 'Asla',
    'Every': 'Her',
    'days': 'günde bir',

    'On the day, its secrets and attachments are erased on every device that syncs. A copy taken before then still holds them.':
      'Belirlenen gün geldiğinde gizli bilgiler ve dosya ekleri eşitlenen bütün cihazlardan silinir. Daha önce alınmış yedeklerde bu bilgiler bulunmaya devam edebilir.',

    'Keep it after all': 'Kaydı silme',
    'In an hour': 'Bir saat sonra',
    'Tomorrow': 'Yarın',
    'In a week': 'Bir hafta sonra',
    'In a month': 'Bir ay sonra',

    'Search': 'Ara'
  };

  const isTurkish = $derived(prefs.language === 'tr');

  function t(text: string): string {
    return isTurkish ? (TR[text] ?? text) : text;
  }

  function moreTags(count: number): string {
    return isTurkish
      ? `${count} etiket daha`
      : `${count} more`;
  }

  function reminderDays(days: number): string {
    return isTurkish
      ? `Her ${days} günde bir`
      : `Every ${days} days`;
  }

  function colourLabel(hue: number): string {
    return isTurkish
      ? `Renk ${hue}`
      : `Color ${hue}`;
  }

  let {
    kind,
    entry,
    current,
    look,
    suggested = [],
    onclose,
    onpick
  }: {
    kind: PickerKind;
    entry?: Detail;
    current?: any;
    look?: {
      title: string;
      site: string | null;
      kind: string;
      color: string | null;
      icon: string | null;
    };
    suggested?: string[];
    onclose: () => void;
    onpick?: (value: any) => void;
  } = $props();

  const HUES = [
    25, 55, 85, 120, 150, 180,
    210, 240, 270, 300, 330, 355
  ];

  let text = $state('');

  const folder = $derived(
    current !== undefined
      ? current
      : entry?.folder
  );

  const tags = $derived<string[]>(
    current !== undefined
      ? current
      : (entry?.tags ?? [])
  );

  const colour = $derived(
    current !== undefined
      ? current
      : entry?.color
  );

  const iconNow = $derived(
    current !== undefined
      ? current
      : entry?.icon
  );

  const seen = $derived(
    look ??
    (
      entry
        ? {
            title: entry.title,
            site: entry.site,
            kind: entry.kind,
            color: entry.color,
            icon: entry.icon
          }
        : {
            title: '',
            site: null,
            kind: 'login',
            color: null,
            icon: null
          }
    )
  );

  const TAGS_AT_FIRST = 12;

  let everyTag = $state(false);

  const allTags = $derived(
    tagStore.mostUsed()
  );

  const shownTags = $derived.by(() => {
    const q = text.trim().toLowerCase();

    const matching = allTags.filter(
      (tag) =>
        !q ||
        tag.toLowerCase().includes(q)
    );

    if (everyTag || q) {
      return matching;
    }

    return [
      ...new Set([
        ...tags.filter(
          (tag) => matching.includes(tag)
        ),
        ...matching
          .filter(
            (tag) => !tags.includes(tag)
          )
          .slice(0, TAGS_AT_FIRST)
      ])
    ];
  });

  const hiddenTags = $derived(
    allTags.filter(
      (tag) =>
        !text.trim() ||
        tag.toLowerCase().includes(
          text.trim().toLowerCase()
        )
    ).length - shownTags.length
  );

  const offeredTags = $derived(
    suggested.filter(
      (tag) =>
        !tags.includes(tag) &&
        !allTags.includes(tag)
    )
  );

  const glyphs = $derived.by(() => {
    const q = text.trim().toLowerCase();

    return Object.entries(
      GLYPH_CHOICES
    ).filter(
      ([id]) =>
        !q ||
        id.includes(q) ||
        glyphName(id).toLowerCase().includes(q)
    );
  });

  const matches = $derived.by(() => {
    const q = text.trim().toLowerCase();

    return brands.all().filter(
      (brand) =>
        !q ||
        brand.name.toLowerCase().includes(q) ||
        brand.otherNames.some(
          (name) =>
            name.toLowerCase().includes(q)
        )
    );
  });

  let brandLimit = $state(96);

  $effect(() => {
    void text;
    brandLimit = 96;
  });

  function more(node: HTMLElement) {
    const watcher = new IntersectionObserver(
      (seen) => {
        if (seen.some((item) => item.isIntersecting)) {
          brandLimit += 96;
        }
      }
    );

    watcher.observe(node);

    return {
      destroy: () => watcher.disconnect()
    };
  }

  const others = $derived.by(() => {
    const q = text.trim().toLowerCase();

    return pass.entries
      .filter(
        (entryItem) =>
          entryItem.id !== entry?.id &&
          (
            !q ||
            entryItem.title.toLowerCase().includes(q)
          )
      )
      .slice(0, 60);
  });

  async function setCommon(
    args: Record<string, unknown>
  ) {
    await pass.change(
      'entry.common',
      {
        id: entry!.id,
        ...args
      }
    );
  }

  function choose(
    field: string,
    value: unknown
  ) {
    if (onpick) {
      onpick(value);
    } else {
      void setCommon({
        [field]: value
      });
    }

    onclose();
  }

  function toggleTag(tag: string) {
    const next = tags.includes(tag)
      ? tags.filter(
          (value) => value !== tag
        )
      : [...tags, tag];

    if (onpick) {
      onpick(next);
    } else {
      void setCommon({
        tags: next
      });
    }
  }

  async function addFolder() {
    const name = text.trim();

    if (!name) return;

    const reply = await pass.change<{
      id: string;
    }>(
      'folder.add',
      { name }
    );

    choose(
      'folder',
      reply.json.id
    );
  }

  function setReminder(days: number | null) {
    const reminder = entry!.reminders;

    void setCommon({
      reminders: {
        change_every_days: days,
        expires_ms: reminder.expires_ms,
        warn_days: reminder.warn_days
      }
    });

    onclose();
  }

  function destructIn(after: number | null) {
    void setCommon({
      destroy_at_ms:
        after === null
          ? null
          : Date.now() + after
    });

    onclose();
  }

  const HOUR = 3_600_000;

  const titles: Record<PickerKind, string> = {
    folder: 'Move to',
    tags: 'Tags',
    colour: 'Color',
    icon: 'Icon',
    reminder: 'Remind me to change it',
    destruct: 'Destroy itself',
    link: 'Link to'
  };
</script>

<Dialog
  title={t(titles[kind])}
  wide={kind === 'icon'}
  {onclose}
>
  {#if kind === 'folder'}

    <div class="stack">

      <div
        style="border:1px solid var(--hair);border-radius:var(--r-m);overflow:hidden"
      >
        <button
          type="button"
          class="set-row"
          onclick={() => choose('folder', null)}
        >
          <Icon name="inventory_2" />

          <span class="text">
            {t('No folder')}
          </span>

          {#if !folder}
            <Icon name="check" />
          {/if}
        </button>

        {#each pass.folders as folderItem (folderItem.id)}
          <button
            type="button"
            class="set-row"
            onclick={() => choose('folder', folderItem.id)}
          >
            <Icon name="folder" />

            <span class="text">
              {folderItem.name}
            </span>

            {#if folder === folderItem.id}
              <Icon name="check" />
            {/if}
          </button>
        {/each}
      </div>

      <div class="gap">
        <div class="grow">
          <Field
            bind:value={text}
            placeholder={t('New folder')}
            onenter={addFolder}
          />
        </div>

        <Btn
          label={t('Add')}
          disabled={!text.trim()}
          onclick={addFolder}
        />
      </div>
    </div>

  {:else if kind === 'tags'}

    <div class="stack">

      {#if offeredTags.length}
        <div>
          <p
            class="dim small"
            style="padding-bottom:6px"
          >
            {t('Suggested')}
          </p>

          <div class="gap wrap">
            {#each offeredTags as tag (tag)}
              <button
                type="button"
                class="chip"
                onclick={() => toggleTag(tag)}
              >
                <Icon name="add" size={14} />
                {tag}
              </button>
            {/each}
          </div>
        </div>
      {/if}

      {#if allTags.length}
        <div>
          <p
            class="dim small"
            style="padding-bottom:6px"
          >
            {t('Click to add or take off. Right-click one to rename or delete it.')}
          </p>

          <div class="gap wrap">
            {#each shownTags as tag (tag)}
              {@const on = tags.includes(tag)}

              <TagChip
                {tag}
                selected={on}
                onclick={() => toggleTag(tag)}
                onremove={on
                  ? () => toggleTag(tag)
                  : undefined}
                onmanage={() => (ui.managingTag = tag)}
              />
            {/each}

            {#if hiddenTags > 0}
              <button
                type="button"
                class="chip"
                onclick={() => (everyTag = true)}
              >
                <Icon name="expand_more" size={14} />
                {moreTags(hiddenTags)}
              </button>
            {/if}
          </div>
        </div>
      {/if}

      <div class="gap">
        <div class="grow">
          <Field
            bind:value={text}
            placeholder={t('New tag')}
            onenter={() => {
              if (text.trim()) {
                toggleTag(text.trim());
                text = '';
              }
            }}
          />
        </div>

        <Btn
          label={t('Add')}
          disabled={!text.trim()}
          onclick={() => {
            toggleTag(text.trim());
            text = '';
          }}
        />
      </div>
    </div>

  {:else if kind === 'colour'}

    <div class="stack">
      <div class="gap wrap">
        {#each HUES as hue}
          <button
            type="button"
            aria-label={colourLabel(hue)}
            style="width:30px;height:30px;border-radius:50%;padding:0;border:{colour === String(hue) ? '2px solid var(--text)' : '0'};background:{oklch(0.58, 0.11, hue)}"
            onclick={() => choose('color', String(hue))}
          ></button>
        {/each}
      </div>

      <button
        type="button"
        class="set-row"
        style="border:1px solid {colour == null ? 'var(--primary)' : 'var(--hair)'};border-radius:var(--r-m)"
        onclick={() => choose('color', null)}
      >
        <Tile
          title={seen.title}
          site={seen.site}
          kind={seen.kind}
          label={null}
          icon={seen.icon}
          size={28}
        />

        <span class="text">
          {t('Use the site\'s own color')}
        </span>

        {#if colour == null}
          <Icon name="check" />
        {/if}
      </button>
    </div>

  {:else if kind === 'icon'}

    <div class="stack">
      <button
        type="button"
        class="set-row"
        style="border:1px solid {iconNow ? 'var(--hair)' : 'var(--primary)'};border-radius:var(--r-m)"
        onclick={() => choose('icon', null)}
      >
        <Tile
          title={seen.title}
          site={seen.site}
          kind={seen.kind}
          label={seen.color}
          icon={null}
          size={36}
        />

        <span class="text">
          <span style="display:block">
            {t('Automatic')}
          </span>

          <span
            class="sub"
            style="display:block"
          >
            {t('The site\'s own mark when it is known, or a letter')}
          </span>
        </span>

        {#if !iconNow}
          <Icon name="check" />
        {/if}
      </button>

      <Field
        bind:value={text}
        placeholder={isTurkish
          ? `${brands.all().length} marka ve simge içinde ara`
          : `Search icons and ${brands.all().length} brands`}
      />

      <div
        class="scroll"
        style="max-height:420px;padding-right:4px"
      >
        {#if glyphs.length}
          <p
            class="dim small gap"
            style="padding:4px 2px 6px"
          >
            <span class="grow">
              {t('Symbols')}
            </span>

            <span>{glyphs.length}</span>
          </p>

          <div
            class="gap wrap"
            style="gap:6px"
          >
            {#each glyphs as [id, glyph] (id)}
              <button
                type="button"
                class="icon-btn"
                class:on={iconNow === `glyph:${id}`}
                title={glyphName(id)}
                aria-label={glyphName(id)}
                aria-pressed={iconNow === `glyph:${id}`}
                style="width:40px;height:40px;background:var(--s1)"
                onclick={() => choose('icon', `glyph:${id}`)}
              >
                <Icon
                  name={glyph}
                  size={20}
                />
              </button>
            {/each}
          </div>
        {/if}

        {#if matches.length}
          <p
            class="dim small gap"
            style="padding:14px 2px 6px"
          >
            <span class="grow">
              {t('Brands')}
            </span>

            <span>{matches.length}</span>
          </p>

          <div
            class="gap wrap"
            style="gap:6px"
          >
            {#each matches.slice(0, brandLimit) as brand (brand.slug)}
              <button
                type="button"
                title={brand.name}
                aria-label={brand.name}
                aria-pressed={iconNow === `brand:${brand.slug}`}
                style="padding:2px;border:2px solid {iconNow === `brand:${brand.slug}` ? 'var(--primary)' : 'transparent'};border-radius:10px;background:none"
                onclick={() => choose('icon', `brand:${brand.slug}`)}
              >
                <Tile
                  title={brand.name}
                  icon="brand:{brand.slug}"
                  size={34}
                />
              </button>
            {/each}

            {#if brandLimit < matches.length}
              <span
                use:more
                style="width:1px;height:1px"
              ></span>
            {/if}
          </div>
        {/if}

        {#if !glyphs.length && !matches.length}
          <p
            class="dim"
            style="padding:12px"
          >
            {#if isTurkish}
              “{text.trim()}” için sonuç bulunamadı.
            {:else}
              Nothing called “{text.trim()}”.
            {/if}
          </p>
        {/if}
      </div>

      <p class="dim small">
        {t('Hover over an icon to see its name. The brand marks come from Simple Icons (CC0) and belong to their owners.')}
      </p>
    </div>

  {:else if kind === 'reminder'}

    <div
      style="border:1px solid var(--hair);border-radius:var(--r-m);overflow:hidden"
    >
      <button
        type="button"
        class="set-row"
        onclick={() => setReminder(null)}
      >
        <span class="text">
          {t('Never')}
        </span>

        {#if !entry?.reminders.change_every_days}
          <Icon name="check" />
        {/if}
      </button>

      {#each [30, 90, 180, 365] as days}
        <button
          type="button"
          class="set-row"
          onclick={() => setReminder(days)}
        >
          <span class="text">
            {reminderDays(days)}
          </span>

          {#if entry?.reminders.change_every_days === days}
            <Icon name="check" />
          {/if}
        </button>
      {/each}
    </div>

  {:else if kind === 'destruct'}

    <div class="stack">
      <p class="dim">
        {t('On the day, its secrets and attachments are erased on every device that syncs. A copy taken before then still holds them.')}
      </p>

      <div
        style="border:1px solid var(--hair);border-radius:var(--r-m);overflow:hidden"
      >
        {#if entry?.destroy_at_ms}
          <button
            type="button"
            class="set-row"
            onclick={() => destructIn(null)}
          >
            <span class="text">
              {t('Keep it after all')}
            </span>
          </button>
        {/if}

        <button
          type="button"
          class="set-row"
          onclick={() => destructIn(HOUR)}
        >
          <span class="text">
            {t('In an hour')}
          </span>
        </button>

        <button
          type="button"
          class="set-row"
          onclick={() => destructIn(24 * HOUR)}
        >
          <span class="text">
            {t('Tomorrow')}
          </span>
        </button>

        <button
          type="button"
          class="set-row"
          onclick={() => destructIn(7 * 24 * HOUR)}
        >
          <span class="text">
            {t('In a week')}
          </span>
        </button>

        <button
          type="button"
          class="set-row"
          onclick={() => destructIn(30 * 24 * HOUR)}
        >
          <span class="text">
            {t('In a month')}
          </span>
        </button>
      </div>
    </div>

  {:else if kind === 'link'}

    <div class="stack">
      <Field
        bind:value={text}
        placeholder={t('Search')}
      />

      <div
        class="scroll"
        style="max-height:320px;border:1px solid var(--hair);border-radius:var(--r-m)"
      >
        {#each others as other (other.id)}
          {@const on = entry?.links.includes(other.id)}

          <button
            type="button"
            class="set-row"
            onclick={() =>
              setCommon({
                links: on
                  ? entry!.links.filter(
                      (link) => link !== other.id
                    )
                  : [...entry!.links, other.id]
              })
            }
          >
            <Icon name={kindIcon(other.kind)} />

            <span class="text ell">
              {other.title}
            </span>

            {#if on}
              <Icon name="check" />
            {/if}
          </button>
        {/each}
      </div>
    </div>

  {/if}

  {#snippet foot()}
    <Btn
      label={t('Done')}
      onclick={onclose}
    />
  {/snippet}
</Dialog>
