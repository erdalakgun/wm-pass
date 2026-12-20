import type { IconName } from '../engine/icons.svelte';
import { prefs } from '../engine/prefs.svelte';

// Turkish translations for vault navigation.
// Internal tab identifiers remain unchanged.

const TR: Record<string, string> = {
  'All items': 'Tüm öğeler',
  'Favorites': 'Favoriler',
  'Codes': 'Doğrulama kodları',
  'Generator': 'Parola oluşturucu',
  'Health': 'Güvenlik durumu',
  'Trash': 'Çöp kutusu',
  'Hidden shelf': 'Gizli raf'
};

function t(text: string): string {
  return prefs.language === 'tr'
    ? (TR[text] ?? text)
    : text;
}

// Every place the sidebar can list.
// Which ones appear and their order remain controlled by preferences.

const RAW_TABS: Record<
  string,
  {
    label: string;
    icon: IconName;
  }
> = {
  all: {
    label: 'All items',
    icon: 'inventory_2'
  },

  favourites: {
    label: 'Favorites',
    icon: 'star'
  },

  codes: {
    label: 'Codes',
    icon: 'pin'
  },

  generator: {
    label: 'Generator',
    icon: 'casino'
  },

  health: {
    label: 'Health',
    icon: 'ecg_heart'
  },

  trash: {
    label: 'Trash',
    icon: 'delete'
  },

  shelf: {
    label: 'Hidden shelf',
    icon: 'visibility_lock'
  }
};

export const TAB_INFO: Record<
  string,
  {
    label: string;
    icon: IconName;
  }
> = Object.fromEntries(
  Object.entries(RAW_TABS).map(
    ([id, info]) => [
      id,
      {
        icon: info.icon,

        get label() {
          return t(info.label);
        }
      }
    ]
  )
);
