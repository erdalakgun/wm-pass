<script lang="ts">
  import Group from '../parts/Group.svelte';
  import Row from '../parts/Row.svelte';
  import { prefs } from '../engine/prefs.svelte';
  import { ui } from '../vault/ui.svelte';
  import Choice from './Choice.svelte';
  import Toggle from './Toggle.svelte';

  const isTurkish = $derived(prefs.language === 'tr');

  const languageOptions = [
    ['system', 'Sistem dili / System'],
    ['tr', 'Türkçe'],
    ['en', 'English']
  ];

  const themeOptions = [
    ['SYSTEM', 'System'],
    ['LIGHT', 'Light'],
    ['DARK', 'Dark'],
    ['OBSIDIAN', 'Black']
  ];

  const densityOptions = [
    ['compact', 'Compact'],
    ['comfortable', 'Comfortable'],
    ['spacious', 'Spacious']
  ];
</script>

<Group title={isTurkish ? 'Dil' : 'Language'}>

  <Choice
    title={isTurkish ? 'Uygulama dili' : 'App language'}
    icon="language"
    pref="language"
    options={languageOptions}
  />

</Group>

<Group title={isTurkish ? 'Arayüz' : 'Interface'}>

  <Row
    title={isTurkish ? 'Tema' : 'Theme'}
    help="action.theme_choose"
    sub={isTurkish
      ? 'Dracula, Catppuccin, Nord, Solarized ve diğerleri veya kendi teman'
      : 'Dracula, Catppuccin, Nord, Solarized and more, or your own'}
    icon="palette"
    value={prefs.theme.name}
    chevron
    onclick={() => ui.go('settings/themes')}
  />

  <Choice
    title={isTurkish ? 'Koyu mod' : 'Dark mode'}
    icon="contrast"
    pref="look"
    options={isTurkish
      ? [
          ['SYSTEM', 'Sistem'],
          ['LIGHT', 'Açık'],
          ['DARK', 'Koyu'],
          ['OBSIDIAN', 'Siyah']
        ]
      : themeOptions}
  />

  <Choice
    title={isTurkish ? 'Satır yüksekliği' : 'Row height'}
    icon="density_medium"
    pref="density"
    options={isTurkish
      ? [
          ['compact', 'Sıkışık'],
          ['comfortable', 'Normal'],
          ['spacious', 'Geniş']
        ]
      : densityOptions}
  />

  <Row
    title={isTurkish ? 'Yazı boyutu' : 'Text size'}
    help="setting.text_scale"
    icon="text_increase"
    value="{prefs.v.text_scale}%"
  >
    <span style="width:160px;display:flex">
      <input
        type="range"
        min="85"
        max="130"
        step="5"
        value={prefs.v.text_scale}
        aria-label={isTurkish ? 'Yazı boyutu' : 'Text size'}
        oninput={(e) =>
          prefs.set(
            'text_scale',
            Number(e.currentTarget.value)
          )
        }
      />
    </span>
  </Row>

</Group>

<Group title={isTurkish ? 'Hareket' : 'Motion'}>

  <Toggle
    title={isTurkish ? 'Animasyonlar' : 'Animations'}
    sub={isTurkish
      ? 'Daha kısa geçişler için kapat.'
      : 'Turn off for shorter transitions.'}
    icon="animation"
    pref="rich_motion"
  />

</Group>
