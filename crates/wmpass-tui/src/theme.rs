//! Colours. The default follows the shield, emerald into teal, on a dark ground. Panes are told
//! apart by shade rather than by lines, so most colours here are worked out from a theme's
//! ground and text, then checked so that text can be read on every shade it is drawn on.
//!
//! A terminal with 256 colours gets the nearest of them ([`Theme::finish`]). One with sixteen
//! gets its own sixteen, and `NO_COLOR` gets none; those two have no shades, so they keep lines
//! around their panes ([`Theme::flat`]).

use ratatui::buffer::Buffer;
use ratatui::style::{Color, Modifier, Style};

use crate::glyphs::Glyphs;

/// The roles a screen paints with.
#[derive(Clone, Copy, Debug, PartialEq, Eq)]
pub struct Theme {
    /// Its name, as saved.
    pub name: &'static str,
    /// Its name, as shown.
    pub label: &'static str,
    /// The ground.
    pub bg: Color,
    /// The sidebar and cards.
    pub surface: Color,
    /// Popups, boxes to type in and chips.
    pub raised: Color,
    /// Thin lines and the empty part of a bar.
    pub line: Color,
    /// Body text.
    pub text: Color,
    /// Secondary text.
    pub mid: Color,
    /// Hints.
    pub low: Color,
    /// The brand colour.
    pub primary: Color,
    /// Its partner, where the shield turns teal.
    pub accent: Color,
    /// Text on the brand colour.
    pub on_primary: Color,
    /// Good.
    pub ok: Color,
    /// Careful.
    pub warn: Color,
    /// Bad.
    pub danger: Color,
    /// Neutral news.
    pub info: Color,
    /// Keys and the other things that are none of the above.
    pub violet: Color,
    /// The selected row.
    pub select: Color,
    /// Whether the terminal draws 24-bit colour. Without it a frame is brought down to 256.
    pub truecolor: bool,
    /// The icon set.
    pub g: Glyphs,
}

type Rgb = (u8, u8, u8);

const fn rgb(hex: u32) -> Color {
    Color::Rgb((hex >> 16) as u8, (hex >> 8) as u8, hex as u8)
}

/// `a` moved towards `b` by `percent`.
const fn blend(a: u32, b: u32, percent: u32) -> Color {
    const fn part(a: u32, b: u32, shift: u32, percent: u32) -> u8 {
        let (a, b) = ((a >> shift) & 0xFF, (b >> shift) & 0xFF);
        ((a * (100 - percent) + b * percent + 50) / 100) as u8
    }
    Color::Rgb(part(a, b, 16, percent), part(a, b, 8, percent), part(a, b, 0, percent))
}

/// A palette: ground, text, primary, accent, ok, warn, danger, info, violet.
const fn palette(name: &'static str, label: &'static str, c: [u32; 9]) -> Theme {
    let [bg, text, primary, accent, ok, warn, danger, info, violet] = c;
    Theme {
        name,
        label,
        bg: rgb(bg),
        surface: blend(bg, text, 5),
        raised: blend(bg, text, 12),
        line: blend(bg, text, 22),
        text: rgb(text),
        mid: blend(bg, text, 70),
        low: blend(bg, text, 50),
        primary: rgb(primary),
        accent: rgb(accent),
        on_primary: rgb(bg),
        ok: rgb(ok),
        warn: rgb(warn),
        danger: rgb(danger),
        info: rgb(info),
        violet: rgb(violet),
        select: blend(bg, primary, 22),
        truecolor: true,
        g: Glyphs { nerd: false },
    }
}

/// Emerald into teal, dark.
pub const NIGHT: Theme =
    palette("night", "Night", [0x0D1312, 0xE2E9E6, 0x34D399, 0x2DD4BF, 0x4ADE80, 0xFBBF24, 0xF87171, 0x60A5FA, 0xC084FC]);

/// The same, light, matching the apps' standard look.
pub const DAY: Theme =
    palette("day", "Day", [0xFAFDFC, 0x171D1B, 0x006A60, 0x00796B, 0x146C2E, 0x8A5300, 0xBA1A1A, 0x0B5FA5, 0x7B3FB5]);

/// The sixteen colours, on whatever ground the terminal has.
pub const ANSI: Theme = Theme {
    name: "ansi",
    label: "Terminal's own colors",
    bg: Color::Reset,
    surface: Color::Reset,
    raised: Color::Reset,
    line: Color::DarkGray,
    text: Color::Reset,
    mid: Color::Gray,
    low: Color::DarkGray,
    primary: Color::Green,
    accent: Color::Cyan,
    on_primary: Color::Black,
    ok: Color::Green,
    warn: Color::Yellow,
    danger: Color::Red,
    info: Color::Blue,
    violet: Color::Magenta,
    select: Color::DarkGray,
    truecolor: true,
    g: Glyphs { nerd: false },
};

/// No colour, for `NO_COLOR` and for screen readers that read styles aloud.
pub const PLAIN: Theme = Theme {
    name: "plain",
    label: "No color",
    line: Color::Reset,
    mid: Color::Reset,
    low: Color::Reset,
    primary: Color::Reset,
    accent: Color::Reset,
    on_primary: Color::Reset,
    ok: Color::Reset,
    warn: Color::Reset,
    danger: Color::Reset,
    info: Color::Reset,
    violet: Color::Reset,
    select: Color::Reset,
    ..ANSI
};

/// Every theme, in the order the picker lists them.
pub const ALL: [Theme; 16] = [
    NIGHT,
    DAY,
    palette("black", "Black", [0x000000, 0xEDEDED, 0x34D399, 0x2DD4BF, 0x4ADE80, 0xFBBF24, 0xF87171, 0x60A5FA, 0xC084FC]),
    palette("dusk", "Catppuccin Mocha", [0x1E1E2E, 0xCDD6F4, 0xA6E3A1, 0x94E2D5, 0xA6E3A1, 0xF9E2AF, 0xF38BA8, 0x89B4FA, 0xCBA6F7]),
    palette("latte", "Catppuccin Latte", [0xEFF1F5, 0x4C4F69, 0x1E66F5, 0x179299, 0x40A02B, 0xDF8E1D, 0xD20F39, 0x209FB5, 0x8839EF]),
    palette("nord", "Nord", [0x2E3440, 0xE5E9F0, 0x88C0D0, 0x8FBCBB, 0xA3BE8C, 0xEBCB8B, 0xBF616A, 0x81A1C1, 0xB48EAD]),
    palette("dracula", "Dracula", [0x282A36, 0xF8F8F2, 0xBD93F9, 0x8BE9FD, 0x50FA7B, 0xFFB86C, 0xFF5555, 0x8BE9FD, 0xFF79C6]),
    palette("tokyo", "Tokyo Night", [0x1A1B26, 0xC0CAF5, 0x7AA2F7, 0x7DCFFF, 0x9ECE6A, 0xE0AF68, 0xF7768E, 0x2AC3DE, 0xBB9AF7]),
    palette("gruvbox", "Gruvbox Dark", [0x282828, 0xEBDBB2, 0xFABD2F, 0x8EC07C, 0xB8BB26, 0xFE8019, 0xFB4934, 0x83A598, 0xD3869B]),
    palette("rose-pine", "Rosé Pine", [0x191724, 0xE0DEF4, 0xEBBCBA, 0x9CCFD8, 0x9CCFD8, 0xF6C177, 0xEB6F92, 0x3E8FB0, 0xC4A7E7]),
    palette("kanagawa", "Kanagawa", [0x1F1F28, 0xDCD7BA, 0x7E9CD8, 0x7AA89F, 0x98BB6C, 0xE6C384, 0xE46876, 0x7FB4CA, 0x957FB8]),
    palette("everforest", "Everforest", [0x2D353B, 0xD3C6AA, 0xA7C080, 0x83C092, 0xA7C080, 0xDBBC7F, 0xE67E80, 0x7FBBB3, 0xD699B6]),
    palette("solarized", "Solarized Dark", [0x002B36, 0xEEE8D5, 0x2AA198, 0x268BD2, 0x859900, 0xB58900, 0xDC322F, 0x268BD2, 0x6C71C4]),
    palette("solarized-light", "Solarized Light", [0xFDF6E3, 0x073642, 0x2AA198, 0x268BD2, 0x859900, 0xB58900, 0xDC322F, 0x268BD2, 0x6C71C4]),
    ANSI,
    PLAIN,
];

/// How many colours a terminal has, going by what it says about itself.
#[derive(Clone, Copy, Debug, PartialEq, Eq)]
enum Depth {
    Sixteen,
    Indexed,
    True,
}

fn depth(var: impl Fn(&str) -> Option<String>) -> Depth {
    let get = |name: &str| var(name).unwrap_or_default().to_lowercase();
    let colorterm = get("COLORTERM");
    let program = get("TERM_PROGRAM");
    if colorterm.contains("truecolor")
        || colorterm.contains("24bit")
        || var("WT_SESSION").is_some()
        || ["iterm.app", "wezterm", "vscode", "ghostty", "hyper", "rio", "warpterminal"].contains(&program.as_str())
    {
        Depth::True
    } else if get("TERM").contains("256color") {
        Depth::Indexed
    } else {
        Depth::Sixteen
    }
}

fn parts(c: Color) -> Option<Rgb> {
    match c {
        Color::Rgb(r, g, b) => Some((r, g, b)),
        _ => None,
    }
}

/// `a` moved towards `b` by `t`, 0 to 1. A colour that is one of the terminal's own cannot be
/// blended, and stays as it is.
pub fn mix(a: Color, b: Color, t: f32) -> Color {
    let (Some(x), Some(y)) = (parts(a), parts(b)) else { return a };
    let t = t.clamp(0.0, 1.0);
    let f = |x: u8, y: u8| (f32::from(x) + (f32::from(y) - f32::from(x)) * t).round() as u8;
    Color::Rgb(f(x.0, y.0), f(x.1, y.1), f(x.2, y.2))
}

/// How far apart two colours are in brightness, 1 to 21, as WCAG measures it. Colours that are
/// the terminal's own are taken to be readable.
pub fn contrast(a: Color, b: Color) -> f32 {
    let (Some(a), Some(b)) = (parts(a), parts(b)) else { return 21.0 };
    let lin = |v: u8| {
        let s = f32::from(v) / 255.0;
        if s <= 0.03928 { s / 12.92 } else { ((s + 0.055) / 1.055).powf(2.4) }
    };
    let light = |c: Rgb| 0.2126 * lin(c.0) + 0.7152 * lin(c.1) + 0.0722 * lin(c.2);
    let (x, y) = (light(a), light(b));
    (x.max(y) + 0.05) / (x.min(y) + 0.05)
}

/// Where a colour is around the wheel, in degrees, or `None` for one that is all but grey.
fn hue(c: Rgb) -> Option<f32> {
    let (r, g, b) = (f32::from(c.0), f32::from(c.1), f32::from(c.2));
    let most = r.max(g).max(b);
    let spread = most - r.min(g).min(b);
    if spread < 30.0 {
        return None;
    }
    let sixth = if most == r {
        (g - b) / spread
    } else if most == g {
        (b - r) / spread + 2.0
    } else {
        (r - g) / spread + 4.0
    };
    Some((sixth * 60.0).rem_euclid(360.0))
}

/// The nearest of xterm's 256: from the 6x6x6 cube or the greys, whichever is closer.
fn nearest(c: Rgb) -> u8 {
    const STEPS: [u8; 6] = [0, 95, 135, 175, 215, 255];
    let level = |v: u8| match v {
        0..48 => 0,
        48..115 => 1,
        _ => (v - 35) / 40,
    };
    let apart = |x: Rgb| {
        let d = |a: u8, b: u8| (i32::from(a) - i32::from(b)).pow(2);
        d(x.0, c.0) + d(x.1, c.1) + d(x.2, c.2)
    };
    let (r, g, b) = (level(c.0), level(c.1), level(c.2));
    let cube = (STEPS[usize::from(r)], STEPS[usize::from(g)], STEPS[usize::from(b)]);
    let average = (u16::from(c.0) + u16::from(c.1) + u16::from(c.2)) / 3;
    let step = (average.saturating_sub(3) / 10).min(23) as u8;
    let grey = 8 + 10 * step;
    if apart((grey, grey, grey)) < apart(cube) { 232 + step } else { 16 + 36 * r + 6 * g + b }
}

impl Theme {
    /// The theme to start with: the saved one if any, else the best this terminal can show.
    pub fn pick(saved: &str) -> Self {
        let depth = depth(|name| std::env::var(name).ok());
        if std::env::var_os("NO_COLOR").is_some_and(|v| !v.is_empty()) {
            return PLAIN.ready(depth == Depth::True);
        }
        let start = if depth == Depth::Sixteen { ANSI } else { NIGHT };
        ALL.iter().find(|t| t.name == saved).unwrap_or(&start).ready(depth == Depth::True)
    }

    /// Another theme, with this one's icons and the same terminal.
    pub fn to(self, next: Self) -> Self {
        Self { g: self.g, ..next.ready(self.truecolor) }
    }

    /// The theme so many places along the list.
    pub fn along(self, by: isize) -> Self {
        let at = ALL.iter().position(|t| t.name == self.name).unwrap_or(0) as isize;
        self.to(ALL[(at + by).rem_euclid(ALL.len() as isize) as usize])
    }

    /// The theme as drawn: its shades told apart, and its text legible on every one of them.
    pub fn ready(mut self, truecolor: bool) -> Self {
        self.truecolor = truecolor;
        if self.flat() {
            return self;
        }
        if !truecolor {
            // Shades this close can come out as one colour of the 256, so each moves on until
            // it has a colour of its own.
            let mut taken = vec![self.seen(self.bg)];
            for shade in [&mut self.surface, &mut self.raised] {
                let from = *shade;
                let index = |c: Color| parts(c).map(nearest);
                if let Some(c) = (0..12).map(|n| mix(from, self.text, n as f32 / 40.0)).find(|c| !taken.contains(&index(*c))) {
                    *shade = c;
                }
                taken.push(index(*shade));
            }
            self.select = self.hued(self.primary, &taken).unwrap_or_else(|| mix(self.raised, self.text, 0.15));
        }
        let strong = self.strong();
        let (grounds, select) = ([self.bg, self.surface, self.raised], self.select);
        let legible = |c: Color, least: f32, on_select: f32| {
            let reads = |c: Color| contrast(c, select) >= on_select && grounds.iter().all(|g| contrast(c, *g) >= least);
            (0..=20).map(|n| mix(c, strong, n as f32 / 20.0)).find(|c| reads(*c)).unwrap_or(strong)
        };
        self.text = legible(self.text, 6.0, 4.5);
        self.mid = legible(self.mid, 4.5, 3.6);
        // Without 24-bit colour a selected row is stronger, and hints on it are drawn as `mid`.
        self.low = legible(self.low, 3.2, if truecolor { 3.0 } else { 1.0 });
        for c in [&mut self.primary, &mut self.accent, &mut self.ok, &mut self.warn, &mut self.danger, &mut self.info, &mut self.violet] {
            *c = legible(*c, 3.6, 3.0);
        }
        self.on_primary = self.on(self.primary);
        self
    }

    /// The quiet one of the 256 nearest in hue to `c` that text can be read on and that is not
    /// `taken`. They have few dark or pale colours, so the nearest to a tint is mostly a grey.
    fn hued(&self, c: Color, taken: &[Option<u8>]) -> Option<Color> {
        const STEPS: [u8; 6] = [0, 95, 135, 175, 215, 255];
        let luma = |c: Rgb| 0.299 * f32::from(c.0) + 0.587 * f32::from(c.1) + 0.114 * f32::from(c.2);
        let wanted = hue(parts(c)?)?;
        let bright = luma(parts(mix(self.bg, c, 0.3))?);
        let cost = |x: Rgb| -> Option<f32> {
            let apart = (hue(x)? - wanted).abs();
            Some(apart.min(360.0 - apart) * 2.0 + (luma(x) - bright).abs())
        };
        (0..216usize)
            .map(|n| (STEPS[n / 36], STEPS[n / 6 % 6], STEPS[n % 6]))
            .filter(|x| contrast(Color::Rgb(x.0, x.1, x.2), self.text) >= 4.5 && !taken.contains(&Some(nearest(*x))))
            .filter_map(|x| cost(x).map(|cost| (cost, x)))
            .min_by(|a, b| a.0.total_cmp(&b.0))
            .map(|(_, x)| Color::Rgb(x.0, x.1, x.2))
    }

    /// Which of the 256 a colour comes out as, where that is what the terminal has.
    fn seen(&self, c: Color) -> Option<u8> {
        parts(c).map(nearest)
    }

    /// Whether the theme has no shades to tell its panes apart, and so needs lines.
    pub fn flat(&self) -> bool {
        parts(self.bg).is_none()
    }

    /// Whether the ground is light.
    pub fn light(&self) -> bool {
        contrast(self.bg, Color::Rgb(0, 0, 0)) > contrast(self.bg, Color::Rgb(255, 255, 255))
    }

    /// Whether colours can be moved between smoothly, for fades and gradients.
    pub fn smooth(&self) -> bool {
        self.truecolor && !self.flat()
    }

    /// What stands out most on the ground.
    fn strong(&self) -> Color {
        if self.light() { Color::Rgb(0, 0, 0) } else { Color::Rgb(255, 255, 255) }
    }

    /// Text over a full-strength colour: near black or white, whichever reads better.
    pub fn on(&self, c: Color) -> Color {
        if self.flat() {
            return self.on_primary;
        }
        let (dark, white) = (rgb(0x0A0F0E), rgb(0xFFFFFF));
        if contrast(dark, c) > contrast(white, c) { dark } else { white }
    }

    /// `c` as a quiet ground over `under`, never so strong that text on it is hard to read. A
    /// flat theme has no quiet grounds.
    pub fn tint(&self, under: Color, c: Color, amount: f32) -> Color {
        if self.flat() {
            return under;
        }
        let mut amount = amount;
        loop {
            let out = mix(under, c, amount);
            let reads = contrast(out, self.text) >= 4.5 && contrast(out, self.mid) >= 3.6 && contrast(out, self.low) >= 3.0;
            if reads || amount <= 0.04 {
                return out;
            }
            amount -= 0.03;
        }
    }

    /// The ground of a selected row of `c`'s colour, which without 24-bit colour could come out
    /// the same as what it lies on.
    pub fn row(&self, under: Color, c: Color, focused: bool) -> Color {
        if !self.truecolor {
            return if focused { self.select } else { self.raised };
        }
        if focused { self.tint(under, c, 0.27) } else { self.tint(under, self.text, 0.07) }
    }

    /// Brings a finished frame down to what the terminal can show.
    pub fn finish(&self, buf: &mut Buffer) {
        if self.flat() {
            for cell in &mut buf.content {
                // Hints are the same grey as the sixteen colours' selected row.
                if cell.fg == cell.bg && cell.bg == Color::DarkGray {
                    cell.fg = Color::White;
                }
            }
        }
        if !self.truecolor {
            for cell in &mut buf.content {
                if cell.bg == self.select && cell.fg == self.low {
                    cell.fg = self.mid;
                }
                for c in [&mut cell.fg, &mut cell.bg] {
                    if let Some(n) = self.seen(*c) {
                        *c = Color::Indexed(n);
                    }
                }
            }
        }
    }

    /// Whether colours are drawn at all, which decides whether selection needs reverse video.
    pub fn colourless(&self) -> bool {
        self.name == "plain"
    }

    /// The ground.
    pub fn base(&self) -> Style {
        Style::new().bg(self.bg).fg(self.text)
    }

    /// A border, brighter when its pane has the keyboard.
    pub fn border(&self, focused: bool) -> Style {
        Style::new().fg(if focused { self.primary } else { self.line })
    }

    /// The selected row.
    pub fn selected(&self, focused: bool) -> Style {
        if self.colourless() {
            return Style::new().add_modifier(Modifier::REVERSED);
        }
        if self.flat() && !focused {
            // The mark beside the row says which it is. Reversed, each colour on the row
            // would be a block of its own.
            return Style::new().add_modifier(Modifier::BOLD);
        }
        Style::new().bg(if focused { self.select } else { self.raised }).fg(self.text)
    }

    /// Secondary text.
    pub fn dim(&self) -> Style {
        Style::new().fg(self.mid)
    }

    /// Hints.
    pub fn faint(&self) -> Style {
        Style::new().fg(self.low)
    }

    /// Body text.
    pub fn body(&self) -> Style {
        Style::new().fg(self.text)
    }

    /// A title.
    pub fn title(&self) -> Style {
        Style::new().fg(self.text).add_modifier(Modifier::BOLD)
    }

    /// A heading over a group.
    pub fn heading(&self) -> Style {
        Style::new().fg(self.low).add_modifier(Modifier::BOLD)
    }

    /// The brand colour as text.
    pub fn brand(&self) -> Style {
        Style::new().fg(self.primary).add_modifier(Modifier::BOLD)
    }

    /// A key name in a list of them.
    pub fn key(&self) -> Style {
        Style::new().fg(self.accent).add_modifier(Modifier::BOLD)
    }

    /// The colour of a strength score, 0 to 4.
    pub fn score(&self, score: u8) -> Color {
        match score {
            0 | 1 => self.danger,
            2 => self.warn,
            3 => self.ok,
            _ => self.primary,
        }
    }

    /// One step along the shield's gradient, `t` from 0 to 1. Plain colours have no steps.
    pub fn gradient(&self, t: f32) -> Color {
        if self.flat() && t >= 0.5 { self.accent } else { mix(self.primary, self.accent, t) }
    }

    /// A colour for an entry, from its colour label or its kind.
    pub fn label(&self, color: Option<&str>, kind: &str) -> Color {
        if self.colourless() {
            return Color::Reset;
        }
        // The apps keep a color as a hue in degrees; the terminal has a handful to show it with.
        if let Some(hue) = color.and_then(|c| c.parse::<u16>().ok()) {
            return match hue % 360 {
                0..=40 | 341..=359 => self.danger,
                41..=100 => self.warn,
                101..=165 => self.ok,
                166..=225 => self.accent,
                226..=260 => self.info,
                _ => self.violet,
            };
        }
        match color.unwrap_or("") {
            "red" => return self.danger,
            "orange" | "yellow" => return self.warn,
            "green" => return self.ok,
            "blue" => return self.info,
            "teal" | "cyan" => return self.accent,
            "purple" | "pink" => return self.violet,
            _ => {}
        }
        match kind {
            "login" => self.primary,
            "card" => self.warn,
            "identity" | "document" => self.info,
            "note" => self.mid,
            "otp" | "recovery" => self.accent,
            "ssh" | "api" | "database" => self.violet,
            _ => self.mid,
        }
    }
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn the_cycle_visits_every_theme() {
        let mut theme = NIGHT.ready(true);
        let mut seen = Vec::new();
        for _ in 0..ALL.len() {
            assert!(!seen.contains(&theme.name), "{} twice", theme.name);
            seen.push(theme.name);
            theme = theme.along(1);
        }
        assert_eq!(theme, NIGHT.ready(true));
        assert_eq!(theme.along(-1).name, "plain");
    }

    #[test]
    fn the_gradient_runs_from_one_end_to_the_other() {
        assert_eq!(NIGHT.gradient(0.0), NIGHT.primary);
        assert_eq!(NIGHT.gradient(1.0), NIGHT.accent);
        assert_eq!(ANSI.gradient(0.9), ANSI.accent);
    }

    #[test]
    fn every_theme_can_be_read() {
        for theme in ALL.iter().filter(|t| !t.flat()) {
            for truecolor in [true, false] {
                let t = theme.ready(truecolor);
                let colours = [t.primary, t.accent, t.ok, t.warn, t.danger, t.info, t.violet];
                for (n, under) in [t.bg, t.surface, t.raised, t.select].into_iter().enumerate() {
                    let name = format!("{} ground {n}", t.name);
                    for (what, c, least) in [("text", t.text, 4.5), ("mid", t.mid, if n == 3 { 3.6 } else { 4.5 }), ("low", t.low, 3.0)] {
                        // There, hints are drawn as `mid` instead.
                        if what == "low" && n == 3 && !truecolor {
                            continue;
                        }
                        assert!(contrast(c, under) >= least, "{name}: {what} {}", contrast(c, under));
                    }
                    for c in colours {
                        assert!(contrast(c, under) >= 3.0, "{name}: {c:?} {}", contrast(c, under));
                    }
                }
                for c in colours {
                    assert!(contrast(t.on(c), c) >= 4.0, "{}: on {c:?}", t.name);
                    for under in [t.bg, t.surface, t.raised] {
                        let row = t.row(under, c, true);
                        assert!(contrast(t.text, row) >= 4.5, "{}: a row of {c:?}", t.name);
                    }
                }
            }
        }
    }

    #[test]
    fn shades_differ_in_256_colours() {
        for theme in ALL.iter().filter(|t| !t.flat()) {
            let t = theme.ready(false);
            let seen: Vec<_> = [t.bg, t.surface, t.raised, t.select].into_iter().map(|c| t.seen(c)).collect();
            for (n, shade) in seen.iter().enumerate() {
                assert!(!seen[..n].contains(shade), "{}: shade {n} of {seen:?}", t.name);
            }
            // The selected row keeps the theme's own colour rather than another grey.
            if let (Some(wanted), Some(row)) = (parts(t.primary).and_then(hue), parts(t.select)) {
                let apart = hue(row).map_or(180.0, |h| (h - wanted).abs());
                assert!(apart.min(360.0 - apart) < 45.0, "{}: {:?} for {:?}", t.name, t.select, t.primary);
            }
        }
    }

    #[test]
    fn the_nearest_of_256() {
        for (c, n) in [((255, 0, 0), 196), ((0, 0, 0), 16), ((255, 255, 255), 231), ((128, 128, 128), 244)] {
            assert_eq!(nearest(c), n);
        }
    }

    #[test]
    fn the_terminal_says_how_many_colours_it_has() {
        let with = |name: &'static str, value: &'static str| depth(move |n| (n == name).then(|| value.to_owned()));
        assert_eq!(with("COLORTERM", "truecolor"), Depth::True);
        assert_eq!(with("TERM_PROGRAM", "ghostty"), Depth::True);
        assert_eq!(with("WT_SESSION", ""), Depth::True);
        assert_eq!(with("TERM", "xterm-256color"), Depth::Indexed);
        assert_eq!(with("TERM", "linux"), Depth::Sixteen);
    }

    #[test]
    fn colours_that_are_the_terminals_own_are_left_alone() {
        assert_eq!(mix(Color::Green, Color::Rgb(0, 0, 0), 0.5), Color::Green);
        assert_eq!(ANSI.ready(false), Theme { truecolor: false, ..ANSI });
        assert_eq!(ANSI.tint(ANSI.bg, ANSI.primary, 0.3), ANSI.bg);
    }
}
