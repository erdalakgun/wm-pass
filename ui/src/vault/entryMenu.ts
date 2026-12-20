import type { MenuItem } from '../engine/host';
import { pass } from '../engine/pass.svelte';
import { prefs } from '../engine/prefs.svelte';
import { host } from '../engine/host';
import type { Summary } from '../engine/types';
import { overlays } from '../parts/floating.svelte';
import { ui } from './ui.svelte';

// Turkish translations for the entry context menu.
// Internal action IDs and vault operations remain unchanged.

const TR: Record<string, string> = {
  'Restore': 'Geri yükle',
  'Delete for good…': 'Kalıcı olarak sil…',
  'Delete for good': 'Kalıcı olarak sil',

  'Copy password': 'Parolayı kopyala',
  'Copy username': 'Kullanıcı adını kopyala',
  'Copy code': 'Kodu kopyala',
  'Open site': 'Siteyi aç',

  'Edit': 'Düzenle',
  'Duplicate': 'Kopyasını oluştur',

  'Remove from favorites': 'Favorilerden çıkar',
  'Add to favorites': 'Favorilere ekle',

  'Unpin': 'Sabitlemeyi kaldır',
  'Pin to the top': 'En üste sabitle',

  'Remove from hidden shelf': 'Gizli raftan çıkar',
  'Move to hidden shelf': 'Gizli rafa taşı',

  'Move to trash': 'Çöp kutusuna taşı',

  'Its password, history and attachments go with it. A backup made before now would still hold them.':
    'Bu kayıtla birlikte parolası, geçmişi ve dosya ekleri de silinecek. Daha önce alınmış yedeklerde bu bilgiler bulunmaya devam edebilir.'
};

function t(text: string): string {
  return prefs.language === 'tr'
    ? (TR[text] ?? text)
    : text;
}

/** A row's right-click menu. */
export function entryMenu(entry: Summary): MenuItem[] {
  if (entry.trashed) {
    return [
      {
        id: 'restore',
        label: t('Restore')
      },
      {
        separator: true
      },
      {
        id: 'purge',
        label: t('Delete for good…'),
        danger: true
      }
    ];
  }

  const items: MenuItem[] = [];

  if (entry.has_password) {
    items.push({
      id: 'password',
      label: t('Copy password')
    });
  }

  if (ui.canDo('username', entry)) {
    items.push({
      id: 'username',
      label: t('Copy username')
    });
  }

  if (entry.has_otp) {
    items.push({
      id: 'code',
      label: t('Copy code')
    });
  }

  if (entry.site) {
    items.push({
      id: 'open_site',
      label: t('Open site')
    });
  }

  if (items.length) {
    items.push({
      separator: true
    });
  }

  items.push(
    {
      id: 'edit',
      label: t('Edit')
    },
    {
      id: 'duplicate',
      label: t('Duplicate')
    },
    {
      id: 'favourite',
      label: entry.favourite
        ? t('Remove from favorites')
        : t('Add to favorites')
    },
    {
      id: 'pin',
      label: entry.pinned
        ? t('Unpin')
        : t('Pin to the top')
    },
    {
      id: 'hide',
      label: entry.hidden
        ? t('Remove from hidden shelf')
        : t('Move to hidden shelf')
    },
    {
      separator: true
    },
    {
      id: 'trash',
      label: t('Move to trash'),
      danger: true
    }
  );

  return items;
}

export async function runEntryMenu(
  choice: string,
  entry: Summary
) {
  switch (choice) {
    case 'restore':
      await pass.change(
        'entry.restore',
        { id: entry.id }
      );
      break;

    case 'purge': {
      const yes = await overlays.ask({
        title: prefs.language === 'tr'
          ? `“${entry.title}” kalıcı olarak silinsin mi?`
          : `Delete “${entry.title}” for good?`,

        body: t(
          'Its password, history and attachments go with it. A backup made before now would still hold them.'
        ),

        action: t('Delete for good'),
        danger: true
      });

      if (yes) {
        await pass.change(
          'entry.purge',
          { id: entry.id }
        );

        if (ui.selected === entry.id) {
          ui.selected = null;
        }
      }

      break;
    }

    case 'duplicate': {
      const made = await pass.change<{
        id: string;
      }>(
        'entry.duplicate',
        { id: entry.id }
      );

      ui.open(made.json.id);
      break;
    }

    case 'pin':
      await pass.change(
        'entry.common',
        {
          id: entry.id,
          pinned: !entry.pinned
        }
      );
      break;

    case 'hide':
      await pass.change(
        'entry.common',
        {
          id: entry.id,
          hidden: !entry.hidden
        }
      );

      if (
        !entry.hidden &&
        ui.selected === entry.id
      ) {
        ui.selected = null;
      }
      break;

    default:
      await ui.perform(
        choice,
        entry
      );
  }

  void host;
}
