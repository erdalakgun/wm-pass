import type { IconName } from '../engine/icons.svelte';

export interface PageInfo {
  id: string;
  title: string;
  group: string;
  icon: IconName;
  parent?: string;
  section?: string;
  sub?: string;
  hub?: boolean;
  desktop?: boolean;
  extension?: boolean;
  mac?: boolean;
  needsNetwork?: boolean;
  viaDesktop?: boolean;
}

export interface Found {
  title: string;
  route: string;
  words?: string;
  desktop?: boolean;
  mac?: boolean;
}

// Translation data is independent of Svelte and application preferences.
// This allows Node.js scripts to import this module safely.

const TR: Record<string, string> = {
  'Protection': 'Koruma',
  'Your vault': 'Kasanız',
  'Backup and sync': 'Yedekleme ve eşitleme',
  'Tools and customizing': 'Araçlar ve özelleştirme',
  'This computer': 'Bu bilgisayar',
  'This app': 'Bu uygulama',

  'Settings': 'Ayarlar',
  'Security': 'Güvenlik',
  'Hidden shelf': 'Gizli raf',
  'Breaches': 'Veri sızıntıları',
  'Health checks': 'Güvenlik kontrolleri',
  'Hardware key': 'Donanım anahtarı',
  'Folders': 'Klasörler',
  'Trash': 'Çöp kutusu',
  'Import': 'İçe aktar',
  'Export': 'Dışa aktar',
  'Backups': 'Yedekler',
  'Sync and accounts': 'Eşitleme ve hesaplar',
  'Nested and shared vaults': 'İç içe ve paylaşılan kasalar',
  'Receive an item': 'Öğe al',
  'Tools': 'Araçlar',
  'Email aliases': 'E-posta takma adresleri',
  'Disposable inbox': 'Geçici gelen kutusu',
  'Username checker': 'Kullanıcı adı denetleyicisi',
  'Compare two passwords': 'İki parolayı karşılaştır',
  'Appearance': 'Görünüm',
  'Style and theme': 'Stil ve tema',
  'Theme': 'Tema',
  'Icons': 'Simgeler',
  'Vault list': 'Kasa listesi',
  'Sidebar': 'Kenar çubuğu',
  'Item page': 'Öğe sayfası',
  'Codes': 'Kodlar',
  'Widgets': 'Widget’lar',
  'Adding and editing': 'Ekleme ve düzenleme',
  'Add menu': 'Ekleme menüsü',
  'Generator': 'Parola oluşturucu',
  'Editor': 'Düzenleyici',
  'Keyboard shortcuts': 'Klavye kısayolları',
  'Desktop app': 'Masaüstü uygulaması',
  'Desktop': 'Masaüstü',
  'Browser extension': 'Tarayıcı uzantısı',
  'SSH agent': 'SSH aracısı',
  'Updates': 'Güncellemeler',
  'Settings file': 'Ayarlar dosyası',
  'Guide': 'Kılavuz',
  'About': 'Hakkında',

  'Addresses and names': 'Adresler ve adlar',
  'Passwords': 'Parolalar',
  'How it looks': 'Görünüm biçimi',
  'What it shows': 'Gösterilenler',
  'New items': 'Yeni öğeler',
  'Changing them': 'Düzenleme',

  'Email aliases, a throwaway inbox, names and comparing':
    'E-posta takma adresleri, geçici gelen kutusu, adlar ve karşılaştırma',

  'A throwaway address for one sign-up':
    'Tek seferlik kayıt için geçici adres',

  'See which sites have a name free':
    'Kullanıcı adının hangi sitelerde boşta olduğunu gör',

  'Theme, icons, the list and the item page':
    'Tema, simgeler, liste ve öğe sayfası',

  'Theme, dark mode, sizes and motion':
    'Tema, koyu mod, boyutlar ve hareket',

  'App icons, site icons and these ones':
    'Uygulama, site ve ayar simgeleri',

  'Layout, sorting, rows and gestures':
    'Düzen, sıralama, satırlar ve hareketler',

  'Pages, what else it lists and the lock button':
    'Sayfalar, liste içeriği ve kilit düğmesi',

  'Buttons, fields and history':
    'Düğmeler, alanlar ve geçmiş',

  'Size, grouping and privacy':
    'Boyut, gruplama ve gizlilik',

  'The quick bar, the lock button and codes':
    'Hızlı çubuk, kilit düğmesi ve kodlar',

  'The add menu, the editor and the generator':
    'Ekleme menüsü, düzenleyici ve parola oluşturucu',

  'Which types are offered, and in what order':
    'Hangi türlerin hangi sırayla sunulacağı',

  'What a new password looks like':
    'Yeni parolanın özellikleri',

  'What starts open or folded':
    'Başlangıçta açık veya kapalı bölümler',

  'Dark mode': 'Koyu mod',
  'Row height': 'Satır yüksekliği',
  'Text size': 'Metin boyutu',
  'Animations': 'Animasyonlar',
  'App icons': 'Uygulama simgeleri',
  'Brand colors': 'Marka renkleri',
  'Shape': 'Şekil',
  'Style': 'Stil',
  'Layout': 'Düzen',
  'Grouping': 'Gruplama',
  'Sort by': 'Sıralama ölçütü',
  'Pinned items first': 'Sabitlenen öğeler önce',
  'Fold logins on one site': 'Aynı sitedeki girişleri grupla',
  'Section headings': 'Bölüm başlıkları',
  'Second line': 'İkinci satır',
  'Small marks': 'Küçük işaretler',
  'Button on the row': 'Satırdaki düğme',
  'Click': 'Tıklama',
  'Double-click': 'Çift tıklama',
  'Open on': 'Açılış sayfası',
  'Lock button': 'Kilitleme düğmesi',

  'Sections open at the start': 'Başlangıçta açık bölümler',
  'Remember what I open': 'Açtığım bölümleri hatırla',
  'Fold less used fields': 'Az kullanılan alanları daralt',
  'Start logins with a password': 'Girişleri parolayla başlat',
  'Click a field to copy it': 'Kopyalamak için alana tıkla',
  'Hide shown secrets after': 'Gösterilen gizli bilgileri süre sonunda gizle',
  'Color digits and symbols': 'Rakamları ve simgeleri renklendir',
  'Old passwords to keep': 'Saklanacak eski parolalar',

  'Size': 'Boyut',
  'Split in two groups': 'İki gruba ayır',
  'Show the next code': 'Sonraki kodu göster',
  'Time ring': 'Zaman halkası',
  'Hide codes until clicked': 'Tıklanana kadar kodları gizle',

  'Type': 'Tür',
  'Length': 'Uzunluk',
  'Avoid look-alikes': 'Benzer karakterlerden kaçın',
  'Show strength in bits': 'Gücü bit cinsinden göster',
  'Problems to list': 'Listelenecek sorunlar',
  'Show the score': 'Puanı göster',

  'Lock after no activity': 'Etkinlik olmadığında kilitle',
  'Lock when the computer sleeps': 'Bilgisayar uykuya geçince kilitle',
  'Lock when the window is hidden': 'Pencere gizlenince kilitle',
  'Block screenshots': 'Ekran görüntülerini engelle',
  'Clear the clipboard after': 'Panoyu süre sonunda temizle',
  'Change it': 'Değiştir',
  'Add a security key': 'Güvenlik anahtarı ekle',
  'Wipe password': 'Silme parolası',
  'Decoy vault': 'Sahte kasa',
  'Emergency kit': 'Acil durum kiti',
  'Allow network features': 'Ağ özelliklerine izin ver',

  'Help buttons': 'Yardım düğmeleri',
  'Tips on new pages': 'Yeni sayfalarda ipuçları',
  'Show the welcome again': 'Karşılama ekranını yeniden göster',
  'Keep deleted items for': 'Silinen öğeleri saklama süresi',

  'Keep running in the tray': 'Sistem tepsisinde çalışmaya devam et',
  'Start hidden': 'Gizli başlat',
  'Open when you sign in': 'Oturum açıldığında başlat',
  'Quick search': 'Hızlı arama',
  'Auto-type': 'Otomatik yazma',
  'Offer widgets': 'Widget sun',
  'Quick bar': 'Hızlı çubuk',
  'Codes on widgets': 'Widget’lardaki kodlar',
  'Codes ahead': 'Sonraki kodlar',
  'Show on widgets': 'Widget’larda göster',
  'Let the extension connect': 'Uzantının bağlanmasına izin ver',
  'Run the SSH agent': 'SSH aracısını çalıştır',
  'Check when WM Pass starts': 'WM Pass açıldığında kontrol et'
};

// Browser language detection.
// Node.js scripts default to English.

function deviceLanguage(): 'tr' | 'en' {
  if (typeof navigator === 'undefined') {
    return 'en';
  }

  const language = navigator.language || 'en';

  return language.toLowerCase().startsWith('tr')
    ? 'tr'
    : 'en';
}

export function translate(text: string): string {
  return deviceLanguage() === 'tr'
    ? TR[text] ?? text
    : text;
}

export const groupTitle = translate;

// Internal group identifiers remain unchanged.

export const GROUPS = [
  'Protection',
  'Your vault',
  'Backup and sync',
  'Tools and customizing',
  'This computer',
  'This app'
];

const RAW_PAGES: PageInfo[] = [
  { id: 'security', title: 'Security', group: 'Protection', icon: 'shield' },
  { id: 'shelf', title: 'Hidden shelf', group: 'Protection', icon: 'visibility_lock' },
  { id: 'breaches', title: 'Breaches', group: 'Protection', icon: 'local_fire_department' },
  { id: 'health', title: 'Health checks', group: 'Protection', icon: 'ecg_heart' },
  { id: 'hardware', title: 'Hardware key', group: 'Protection', icon: 'security_key', parent: 'security' },

  { id: 'folders', title: 'Folders', group: 'Your vault', icon: 'folder' },
  { id: 'trash', title: 'Trash', group: 'Your vault', icon: 'delete' },
  { id: 'import', title: 'Import', group: 'Your vault', icon: 'download' },
  { id: 'export', title: 'Export', group: 'Your vault', icon: 'upload' },

  { id: 'backup', title: 'Backups', group: 'Backup and sync', icon: 'backup' },
  { id: 'sync', title: 'Sync and accounts', group: 'Backup and sync', icon: 'sync' },
  { id: 'vaults', title: 'Nested and shared vaults', group: 'Backup and sync', icon: 'family_restroom', parent: 'sync' },
  { id: 'receive', title: 'Receive an item', group: 'Backup and sync', icon: 'qr_code_scanner', parent: 'sync' },

  { id: 'tools', title: 'Tools', group: 'Tools and customizing', icon: 'widgets', hub: true, sub: 'Email aliases, a throwaway inbox, names and comparing' },
  { id: 'aliases', title: 'Email aliases', group: 'Tools and customizing', icon: 'alternate_email', parent: 'tools', section: 'Addresses and names', sub: 'SimpleLogin, addy.io, Firefox Relay, DuckDuckGo' },
  { id: 'inbox', title: 'Disposable inbox', group: 'Tools and customizing', icon: 'inbox', parent: 'tools', section: 'Addresses and names', sub: 'A throwaway address for one sign-up', needsNetwork: true },
  { id: 'usernames', title: 'Username checker', group: 'Tools and customizing', icon: 'person_search', parent: 'tools', section: 'Addresses and names', sub: 'See which sites have a name free', needsNetwork: true, viaDesktop: true },
  { id: 'compare', title: 'Compare two passwords', group: 'Tools and customizing', icon: 'balance', parent: 'tools', section: 'Passwords' },

  { id: 'appearance', title: 'Appearance', group: 'Tools and customizing', icon: 'palette', hub: true, sub: 'Theme, icons, the list and the item page' },
  { id: 'look', title: 'Style and theme', group: 'Tools and customizing', icon: 'palette', parent: 'appearance', section: 'How it looks', sub: 'Theme, dark mode, sizes and motion' },
  { id: 'themes', title: 'Theme', group: 'Tools and customizing', icon: 'palette', parent: 'look' },
  { id: 'icons', title: 'Icons', group: 'Tools and customizing', icon: 'image', parent: 'appearance', section: 'How it looks', sub: 'App icons, site icons and these ones' },
  { id: 'list', title: 'Vault list', group: 'Tools and customizing', icon: 'view_agenda', parent: 'appearance', section: 'What it shows', sub: 'Layout, sorting, rows and gestures' },
  { id: 'navigation', title: 'Sidebar', group: 'Tools and customizing', icon: 'dashboard', parent: 'appearance', section: 'What it shows', sub: 'Pages, what else it lists and the lock button' },
  { id: 'entry', title: 'Item page', group: 'Tools and customizing', icon: 'description', parent: 'appearance', section: 'What it shows', sub: 'Buttons, fields and history' },
  { id: 'codes', title: 'Codes', group: 'Tools and customizing', icon: 'pin', parent: 'appearance', section: 'What it shows', sub: 'Size, grouping and privacy' },
  { id: 'widgets', title: 'Widgets', group: 'Tools and customizing', icon: 'widgets', parent: 'appearance', section: 'What it shows', sub: 'The quick bar, the lock button and codes', desktop: true, mac: true },

  { id: 'editing', title: 'Adding and editing', group: 'Tools and customizing', icon: 'edit', hub: true, sub: 'The add menu, the editor and the generator' },
  { id: 'add', title: 'Add menu', group: 'Tools and customizing', icon: 'add', parent: 'editing', section: 'New items', sub: 'Which types are offered, and in what order' },
  { id: 'generator', title: 'Generator', group: 'Tools and customizing', icon: 'casino', parent: 'editing', section: 'New items', sub: 'What a new password looks like' },
  { id: 'editor', title: 'Editor', group: 'Tools and customizing', icon: 'edit', parent: 'editing', section: 'Changing them', sub: 'What starts open or folded' },
  { id: 'shortcuts', title: 'Keyboard shortcuts', group: 'Tools and customizing', icon: 'keyboard' },

  { id: 'desktop-link', title: 'Desktop app', group: 'This computer', icon: 'computer', extension: true },
  { id: 'desktop', title: 'Desktop', group: 'This computer', icon: 'computer', desktop: true },
  { id: 'browser', title: 'Browser extension', group: 'This computer', icon: 'extension', desktop: true },
  { id: 'ssh', title: 'SSH agent', group: 'This computer', icon: 'terminal', desktop: true },
  { id: 'updates', title: 'Updates', group: 'This computer', icon: 'update', desktop: true },

  { id: 'file', title: 'Settings file', group: 'This app', icon: 'import_export' },
  { id: 'guide', title: 'Guide', group: 'This app', icon: 'help' },
  { id: 'about', title: 'About', group: 'This app', icon: 'info' }
];

export const PAGES: PageInfo[] = RAW_PAGES.map((raw) => ({
  ...raw,

  get title() {
    return translate(raw.title);
  },

  get section() {
    return raw.section
      ? translate(raw.section)
      : undefined;
  },

  get sub() {
    return raw.sub
      ? translate(raw.sub)
      : undefined;
  }
}));

export function pageById(id: string): PageInfo | undefined {
  return PAGES.find((p) => p.id === id);
}

export function ancestors(id: string): PageInfo[] {
  const out: PageInfo[] = [];

  for (
    let p = pageById(id)?.parent;
    p;
    p = pageById(p)?.parent
  ) {
    const info = pageById(p);

    if (!info) break;

    out.unshift(info);
  }

  return out;
}

export function rootOf(id: string): string {
  return ancestors(id)[0]?.id ?? id;
}

export function trail(id: string): string {
  return [
    translate('Settings'),
    ...ancestors(id).map((p) => p.title),
    pageById(id)?.title
  ]
    .filter(Boolean)
    .join(', ');
}

export function whereOf(found: Found): string {
  const above = ancestors(found.route).map((p) => p.title);
  const page = pageById(found.route);

  const path =
    page && page.title !== found.title
      ? [...above, page.title]
      : above;

  return path.length
    ? path.join(', ')
    : translate('Settings');
}

const RAW_SEARCH_INDEX: Found[] = [
  { title: 'Appearance', route: 'appearance', words: 'look theme icons list customise customize' },
  { title: 'Adding and editing', route: 'editing', words: 'new item add menu editor generator customise customize' },
  { title: 'Tools', route: 'tools', words: 'aliases inbox username compare utilities' },
  { title: 'Theme', route: 'look', words: 'dracula catppuccin nord solarized gruvbox colours colors dark colors' },
  { title: 'Dark mode', route: 'look', words: 'light black amoled system' },
  { title: 'Row height', route: 'look', words: 'density compact spacious' },
  { title: 'Text size', route: 'look', words: 'font zoom scale bigger' },
  { title: 'Animations', route: 'look', words: 'motion reduce' },
  { title: 'App icons', route: 'icons', words: 'material symbols rounded sharp light phosphor lucide glyphs' },
  { title: 'Brand colors', route: 'icons', words: 'site icons logo simple icons favicon letters' },
  { title: 'Shape', route: 'icons', words: 'circle square rounded' },
  { title: 'Style', route: 'icons', words: 'settings icons tile coloured background colored' },
  { title: 'Layout', route: 'list', words: 'grid compact list' },
  { title: 'Grouping', route: 'list', words: 'folder site' },
  { title: 'Sort by', route: 'list', words: 'order name changed type' },
  { title: 'Pinned items first', route: 'list' },
  { title: 'Fold logins on one site', route: 'list', words: 'multiple accounts' },
  { title: 'Section headings', route: 'list' },
  { title: 'Second line', route: 'list', words: 'username subtitle' },
  { title: 'Small marks', route: 'list', words: 'badges star' },
  { title: 'Button on the row', route: 'list', words: 'copy' },
  { title: 'Click', route: 'list', words: 'gesture tap' },
  { title: 'Double-click', route: 'list', words: 'gesture' },
  { title: 'Sidebar', route: 'navigation', words: 'tabs order navigation pages' },
  { title: 'Open on', route: 'navigation', words: 'start page last' },
  { title: 'Lock button', route: 'navigation', words: 'padlock' },
  { title: 'Add menu', route: 'add', words: 'types kinds new item order hide' },
  { title: 'Sections open at the start', route: 'editor', words: 'fold collapse minimise minimize' },
  { title: 'Remember what I open', route: 'editor' },
  { title: 'Fold less used fields', route: 'editor', words: 'details' },
  { title: 'Start logins with a password', route: 'editor', words: 'generate' },
  { title: 'Click a field to copy it', route: 'entry' },
  { title: 'Hide shown secrets after', route: 'entry', words: 'reveal timeout' },
  { title: 'Color digits and symbols', route: 'entry', words: 'password colors' },
  { title: 'Old passwords to keep', route: 'entry', words: 'history' },
  { title: 'Size', route: 'codes', words: 'totp digits big' },
  { title: 'Split in two groups', route: 'codes', words: 'totp' },
  { title: 'Show the next code', route: 'codes', words: 'totp' },
  { title: 'Time ring', route: 'codes', words: 'totp timer' },
  { title: 'Hide codes until clicked', route: 'codes', words: 'privacy totp' },
  { title: 'Type', route: 'generator', words: 'password words pin passphrase default' },
  { title: 'Length', route: 'generator', words: 'default' },
  { title: 'Avoid look-alikes', route: 'generator', words: 'ambiguous' },
  { title: 'Show strength in bits', route: 'generator', words: 'entropy' },
  { title: 'Problems to list', route: 'health', words: 'weak reused breach second factor duplicates' },
  { title: 'Show the score', route: 'health' },
  { title: 'Lock after no activity', route: 'security', words: 'auto-lock timeout' },
  { title: 'Lock when the computer sleeps', route: 'security' },
  { title: 'Lock when the window is hidden', route: 'security', words: 'tray' },
  { title: 'Block screenshots', route: 'security', words: 'capture screen sharing' },
  { title: 'Clear the clipboard after', route: 'security', words: 'copy timeout' },
  { title: 'Change it', route: 'security', words: 'master password rekey' },
  { title: 'Add a security key', route: 'security', words: 'yubikey fido hardware' },
  { title: 'Wipe password', route: 'security', words: 'duress panic' },
  { title: 'Decoy vault', route: 'security', words: 'duress hidden' },
  { title: 'Emergency kit', route: 'security', words: 'shamir trusted' },
  { title: 'Allow network features', route: 'security', words: 'offline internet' },
  { title: 'Backups', route: 'backup', words: 'webdav s3 restore schedule' },
  { title: 'Sync and accounts', route: 'sync', words: 'bitwarden keepass lan server pair' },
  { title: 'Nested and shared vaults', route: 'vaults', words: 'family share vault inside' },
  { title: 'Keyboard shortcuts', route: 'shortcuts', words: 'hotkey chord' },
  { title: 'Settings file', route: 'file', words: 'export import reset backup' },
  { title: 'Guide', route: 'guide', words: 'help manual tour tutorial explain how what is' },
  { title: 'Help buttons', route: 'guide', words: 'question mark explain' },
  { title: 'Tips on new pages', route: 'guide', words: 'hints first time' },
  { title: 'Show the welcome again', route: 'guide', words: 'tour start onboarding' },
  { title: 'Email aliases', route: 'aliases', words: 'simplelogin addy relay duckduckgo' },
  { title: 'Breaches', route: 'breaches', words: 'hibp leak' },
  { title: 'Import', route: 'import', words: '1password bitwarden chrome keepass csv' },
  { title: 'Export', route: 'export', words: 'csv json kdbx' },
  { title: 'Keep deleted items for', route: 'trash', words: 'retention' },
  { title: 'Keep running in the tray', route: 'desktop', words: 'close minimise background minimize', desktop: true },
  { title: 'Start hidden', route: 'desktop', desktop: true },
  { title: 'Open when you sign in', route: 'desktop', words: 'autostart login startup', desktop: true },
  { title: 'Quick search', route: 'desktop', words: 'global shortcut palette hotkey', desktop: true },
  { title: 'Auto-type', route: 'desktop', words: 'type fill', desktop: true },
  { title: 'Offer widgets', route: 'widgets', mac: true, words: 'widget gallery notification centre center mac', desktop: true },
  { title: 'Quick bar', route: 'widgets', mac: true, words: 'widget buttons order', desktop: true },
  { title: 'Lock button', route: 'widgets', mac: true, words: 'widget panic lock', desktop: true },
  { title: 'Codes on widgets', route: 'widgets', mac: true, words: 'widget totp pick choose', desktop: true },
  { title: 'Codes ahead', route: 'widgets', mac: true, words: 'widget totp future refresh', desktop: true },
  { title: 'Show on widgets', route: 'security', mac: true, words: 'widget codes favorites totp', desktop: true },
  { title: 'Let the extension connect', route: 'browser', words: 'chrome firefox bridge native messaging', desktop: true },
  { title: 'Run the SSH agent', route: 'ssh', words: 'ssh-add git keys', desktop: true },
  { title: 'Check when WM Pass starts', route: 'updates', words: 'update version', desktop: true }
];

export const SEARCH_INDEX: Found[] = RAW_SEARCH_INDEX.map((raw) => ({
  ...raw,

  get title() {
    return translate(raw.title);
  },

  get words() {
    return `${raw.words ?? ''} ${TR[raw.title] ?? ''} ${raw.title}`;
  }
}));
