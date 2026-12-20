<script lang="ts">
  import Btn from '../parts/Btn.svelte';
  import Dialog from '../parts/Dialog.svelte';
  import Row from '../parts/Row.svelte';
  import Spinner from '../parts/Spinner.svelte';
  import { host, type SavedNetwork } from '../engine/host';
  import { consumeText, pass } from '../engine/pass.svelte';
  import { prefs } from '../engine/prefs.svelte';

  // Turkish localization for saved Wi-Fi networks.
  // Network identifiers, security values and vault operations
  // remain unchanged.

  const TR: Record<string, string> = {
    'Saved on this computer': 'Bu bilgisayarda kayıtlı ağlar',
    'Reading saved networks…': 'Kayıtlı ağlar okunuyor…',
    'This computer has no saved networks.':
      'Bu bilgisayarda kayıtlı Wi-Fi ağı bulunamadı.',

    'Pick one to fill in its name, security and password.':
      'Ağ adını, güvenlik türünü ve parolasını doldurmak için bir ağ seçin.',

    'Ticked ones become Wi-Fi items.':
      'İşaretlenen ağlar Wi-Fi kaydı olarak kasaya eklenir.',

    'Ticking one that is already in your vault updates its item instead of adding a copy.':
      'Kasada zaten bulunan bir ağı işaretlerseniz yeni kopya eklenmez, mevcut kayıt güncellenir.',

    'Untick all': 'Tüm seçimleri kaldır',
    'Tick all': 'Tümünü seç',

    'Add networks': 'Ağları ekle',
    'Done': 'Tamam',
    'Cancel': 'İptal',
    'Close': 'Kapat',

    'Enterprise': 'Kurumsal',
    'Open': 'Açık',
    'in your vault': 'kasanızda kayıtlı',

    'Updated its item': 'Mevcut kayıt güncellendi',
    'Added': 'Eklendi',
    'Already in your vault, left as it was':
      'Zaten kasanızda kayıtlı, değiştirilmedi',

    'Nothing was added.': 'Hiçbir ağ eklenmedi.',
    'no reason was given': 'Hata nedeni belirtilmedi.'
  };

  const isTurkish = $derived(prefs.language === 'tr');

  function t(text: string): string {
    return isTurkish ? (TR[text] ?? text) : text;
  }

  function networkWord(count: number): string {
    if (isTurkish) return 'ağ';
    return count === 1 ? 'network' : 'networks';
  }

  function addText(count: number): string {
    return isTurkish
      ? `${count} ağ ekle`
      : `Add ${count} ${networkWord(count)}`;
  }

  function updateText(count: number): string {
    return isTurkish
      ? `${count} ağı güncelle`
      : `Update ${count} ${networkWord(count)}`;
  }

  function addUpdateText(
    added: number,
    updated: number
  ): string {
    return isTurkish
      ? `${added} ağ ekle, ${updated} ağı güncelle`
      : `Add ${added}, update ${updated}`;
  }

  function savingText(
    at: number,
    total: number
  ): string {
    return isTurkish
      ? `${total} ağdan ${at}. ağ kaydediliyor…`
      : `Saving ${at} of ${total}…`;
  }

  function addedText(count: number): string {
    if (isTurkish) {
      return `${count} ağ eklendi.`;
    }

    return count === 1
      ? 'Added 1 network.'
      : `Added ${count} networks.`;
  }

  function updatedText(count: number): string {
    if (isTurkish) {
      return `Kasada bulunan ${count} ağ güncellendi.`;
    }

    return count === 1
      ? 'Updated 1 that was already in your vault.'
      : `Updated ${count} that were already in your vault.`;
  }

  function failedText(count: number): string {
    if (isTurkish) {
      return `${count} ağ kaydedilemedi.`;
    }

    return count === 1
      ? '1 could not be saved.'
      : `${count} could not be saved.`;
  }

  function failureText(reason: string): string {
    return isTurkish
      ? `Kaydedilemedi: ${reason}`
      : `Not saved: ${reason}`;
  }

  function securityText(value: string): string {
    return t(SECURITY[value] ?? value);
  }

  function networkSubtitle(
    network: SavedNetwork
  ): string {
    const security = securityText(network.security);

    return inVault.has(network.ssid)
      ? isTurkish
        ? `${security}, kasanızda kayıtlı`
        : `${security}, in your vault`
      : security;
  }

  let {
    onclose,
    onpick,
    onfinished
  }: {
    onclose: () => void;
    onpick?: (
      network: SavedNetwork,
      password: string
    ) => void;
    onfinished?: (summary: string) => void;
  } = $props();

  const saved = host().savedWifi!;

  // Security values must remain unchanged.
  const SECURITY: Record<string, string> = {
    sae: 'WPA3',
    wpa: 'WPA',
    wep: 'WEP',
    eap: 'Enterprise',
    open: 'Open'
  };

  let networks = $state<SavedNetwork[] | null>(null);
  let problem = $state<string | null>(null);
  let busy = $state<string | null>(null);
  let chosen = $state<string[]>([]);

  let saving = $state<{
    at: number;
    of: number;
  } | null>(null);

  let outcomes = $state<
    Record<string, {
      text: string;
      failed: boolean;
    }> | null
  >(null);

  let summary = $state('');

  // The button label is preserved while the operation runs.
  let clickedLabel = $state('');

  // Find networks already stored in the vault.
  const inVault = $derived.by(() => {
    const found = new Map<string, string>();

    for (const entry of pass.entries) {
      if (
        entry.kind !== 'wifi' ||
        entry.trashed
      ) {
        continue;
      }

      for (const name of [
        entry.title,
        entry.subtitle
      ]) {
        if (name && !found.has(name)) {
          found.set(name, entry.id);
        }
      }
    }

    return found;
  });

  const picked = $derived(
    networks?.filter(
      (network) => chosen.includes(network.id)
    ) ?? []
  );

  const updates = $derived(
    picked.filter(
      (network) => inVault.has(network.ssid)
    ).length
  );

  const adds = $derived(
    picked.length - updates
  );

  const addLabel = $derived(
    picked.length === 0
      ? t('Add networks')
      : updates === 0
        ? addText(adds)
        : adds === 0
          ? updateText(updates)
          : addUpdateText(adds, updates)
  );

  function why(failure: unknown): string {
    return (
      (failure as { message?: string })?.message ||
      String(failure) ||
      'no reason was given'
    );
  }

  // Load the saved networks.
  $effect(() => {
    saved.list().then(
      (found) => {
        networks = found;

        chosen = saved.asks
          ? []
          : found
              .filter(
                (network) =>
                  !inVault.has(network.ssid)
              )
              .map((network) => network.id);
      },
      (failure) => {
        problem = why(failure);
      }
    );
  });

  const allTicked = $derived(
    !!networks?.length &&
    chosen.length === networks.length
  );

  function tickAll() {
    chosen = allTicked
      ? []
      : (networks ?? []).map(
          (network) => network.id
        );
  }

  function toggle(network: SavedNetwork) {
    chosen = chosen.includes(network.id)
      ? chosen.filter(
          (id) => id !== network.id
        )
      : [...chosen, network.id];
  }

  // Passwords are only read when required.
  async function readPassword(
    network: SavedNetwork
  ): Promise<string> {
    return network.security === 'open'
      ? ''
      : consumeText(
          await saved.password(network.id)
        );
  }

  async function pick(network: SavedNetwork) {
    busy = network.ssid;
    problem = null;

    try {
      onpick!(
        network,
        await readPassword(network)
      );

      onclose();
    } catch (failure) {
      problem = why(failure);
    } finally {
      busy = null;
    }
  }

  // Add selected networks or update existing records.
  async function addChosen() {
    const list = picked;

    const done: Record<
      string,
      {
        text: string;
        failed: boolean;
      }
    > = {};

    let added = 0;
    let updated = 0;
    let failed = 0;

    clickedLabel = addLabel;
    problem = null;

    for (const [at, network] of list.entries()) {
      saving = {
        at,
        of: list.length
      };

      const existing = inVault.get(network.ssid);

      try {
        const password = await readPassword(network);

        const id =
          existing ??
          (
            await pass.change<{ id: string }>(
              'entry.create',
              {
                kind: 'wifi',
                title: network.ssid,
                fields: {
                  ssid: network.ssid,
                  security: network.security,
                  hidden_ssid: network.hidden
                }
              }
            )
          ).json.id;

        if (password) {
          const bytes = new TextEncoder().encode(
            password
          );

          try {
            await pass.change(
              'entry.set_secret',
              {
                id,
                field: 'password'
              },
              {
                secret: bytes
              }
            );
          } finally {
            bytes.fill(0);
          }
        }

        if (existing) {
          updated++;
        } else {
          added++;
        }

        done[network.id] = {
          text: existing
            ? 'Updated its item'
            : 'Added',
          failed: false
        };
      } catch (failure) {
        failed++;

        done[network.id] = {
          text: `Not saved: ${why(failure)}`,
          failed: true
        };
      }
    }

    for (const network of networks ?? []) {
      if (
        !done[network.id] &&
        inVault.has(network.ssid)
      ) {
        done[network.id] = {
          text: 'Already in your vault, left as it was',
          failed: false
        };
      }
    }

    saving = null;
    outcomes = done;

    summary =
      [
        added === 0
          ? null
          : addedText(added),

        updated === 0
          ? null
          : updatedText(updated),

        failed === 0
          ? null
          : failedText(failed)
      ]
        .filter(Boolean)
        .join(' ') || t('Nothing was added.');
  }

  function outcomeText(text: string): string {
    if (text.startsWith('Not saved: ')) {
      return failureText(
        text.slice('Not saved: '.length)
      );
    }

    return t(text);
  }

  function finish() {
    onfinished?.(summary);
    onclose();
  }
</script>

<Dialog
  title={t('Saved on this computer')}
  onclose={saving ? undefined : onclose}
>
  {#if networks === null && !problem}

    <p class="dim gap">
      <Spinner />
      {t('Reading saved networks…')}
    </p>

  {:else if networks?.length === 0}

    <p class="dim">
      {t('This computer has no saved networks.')}
    </p>

  {:else if networks && outcomes}

    <p>{summary}</p>

    <div class="list">
      {#each networks.filter(
        (network) => outcomes![network.id]
      ) as network (network.id)}

        <Row
          title={network.ssid}
          sub={outcomeText(outcomes[network.id].text)}
          icon={outcomes[network.id].failed
            ? 'error'
            : 'wifi'}
          danger={outcomes[network.id].failed}
        />

      {/each}
    </div>

  {:else if networks && saving}

    <p class="dim gap">
      <Spinner />
      {savingText(saving.at + 1, saving.of)}
    </p>

    {#if saved.asks}
      <p class="dimmer small">
        {saved.asks}
      </p>
    {/if}

  {:else if networks}

    {#if onpick}

      <p class="dim">
        {t('Pick one to fill in its name, security and password.')}
      </p>

    {:else}

      <p class="dim">
        {t('Ticked ones become Wi-Fi items.')}

        {#if networks.some(
          (network) => inVault.has(network.ssid)
        )}
          {' '}
          {t('Ticking one that is already in your vault updates its item instead of adding a copy.')}
        {/if}
      </p>

    {/if}

    {#if saved.asks}
      <p class="dimmer small">
        {saved.asks}
      </p>
    {/if}

    {#if !onpick && networks.length > 1}

      <div class="row-end">
        <Btn
          label={allTicked
            ? t('Untick all')
            : t('Tick all')}
          variant="quiet"
          onclick={tickAll}
        />
      </div>

    {/if}

    <div class="list">
      {#each networks as network (network.id)}

        {@const sub = networkSubtitle(network)}

        {#if onpick}

          <Row
            title={network.ssid}
            {sub}
            icon="wifi"
            onclick={() =>
              busy === null &&
              void pick(network)
            }
          >
            {#if busy === network.ssid}
              <Spinner />
            {/if}
          </Row>

        {:else}

          <Row
            title={network.ssid}
            {sub}
            icon="wifi"
            onclick={() => toggle(network)}
          >
            <input
              type="checkbox"
              checked={chosen.includes(network.id)}
              onchange={() => toggle(network)}
              aria-label={network.ssid}
            />
          </Row>

        {/if}

      {/each}
    </div>

  {/if}

  {#if problem}
    <p class="danger-text">
      {t(problem)}
    </p>
  {/if}

  {#snippet foot()}

    {#if outcomes}

      <Btn
        label={t('Done')}
        variant="primary"
        onclick={finish}
      />

    {:else if !onpick && networks?.length}

      <Btn
        label={t('Cancel')}
        onclick={onclose}
        disabled={!!saving}
      />

      <Btn
        label={saving ? clickedLabel : addLabel}
        variant="primary"
        disabled={picked.length === 0 || !!saving}
        onclick={addChosen}
      />

    {:else}

      <Btn
        label={t('Close')}
        onclick={onclose}
      />

    {/if}

  {/snippet}
</Dialog>

<style>
  .row-end {
    display: flex;
    justify-content: flex-end;
  }

  .list {
    border: 1px solid var(--hair);
    border-radius: var(--r-m);
    overflow: auto;
    max-height: 50vh;
  }
</style>
