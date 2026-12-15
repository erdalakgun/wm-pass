//! What moves: a page comes up from its ground when it is turned to, a popup fades in while the
//! page behind it dims, and so does a message.
//!
//! Only times are kept between frames, never what a frame showed. A secret that has been hidden
//! or locked away is gone from the very next frame, with nothing left of it to fade out.

use std::time::{Duration, Instant};

use ratatui::buffer::Buffer;
use ratatui::layout::Rect;
use ratatui::style::{Color, Modifier};

use crate::theme::{Theme, mix};

const PAGE: f32 = 0.16;
const POPUP: f32 = 0.16;
const MESSAGE: f32 = 0.2;

/// What is on screen, as far as movement goes. A change in one starts its movement.
#[derive(Clone, Copy, Debug, Default, PartialEq, Eq)]
pub struct Shown {
    /// The page: the door, or a tab.
    pub page: u8,
    /// The popup over it, 0 for none.
    pub popup: u8,
    /// When the message was said.
    pub message: Option<Instant>,
}

/// How far along each movement is, 1 for done.
#[derive(Debug)]
pub struct Motion {
    last: Option<Instant>,
    shown: Shown,
    page: f32,
    popup: f32,
    message: f32,
}

impl Default for Motion {
    fn default() -> Self {
        Self { last: None, shown: Shown::default(), page: 1.0, popup: 1.0, message: 1.0 }
    }
}

impl Motion {
    /// Whether the next frame is wanted soon.
    pub fn running(&self) -> bool {
        self.page.min(self.popup).min(self.message) < 1.0
    }

    /// Starts a frame showing `shown`. Without `on`, everything is there at once.
    pub fn begin(&mut self, shown: Shown, on: bool) {
        let now = Instant::now();
        // After a rest, time starts again with the first moving frame, or it would be over
        // before it was seen.
        let since = self.last.filter(|_| self.running()).map_or(Duration::ZERO, |last| now.duration_since(last));
        self.last = Some(now);
        self.step(shown, on, since.as_secs_f32().min(0.06));
    }

    fn step(&mut self, shown: Shown, on: bool, seconds: f32) {
        let was = std::mem::replace(&mut self.shown, shown);
        if !on {
            (self.page, self.popup, self.message) = (1.0, 1.0, 1.0);
            return;
        }
        let along = |t: &mut f32, changed: bool, whole: f32| *t = if changed { 0.0 } else { (*t + seconds / whole).min(1.0) };
        along(&mut self.page, was.page != shown.page, PAGE);
        along(&mut self.popup, was.popup != shown.popup && shown.popup != 0, POPUP);
        along(&mut self.message, was.message != shown.message && shown.message.is_some(), MESSAGE);
    }

    /// Brings a page's text up out of its ground.
    pub fn page(&self, buf: &mut Buffer, area: Rect) {
        rise(buf, area, ease(self.page));
    }

    /// Brings a message up.
    pub fn message(&self, buf: &mut Buffer, area: Rect) {
        rise(buf, area, ease(self.message));
    }

    /// Dims what is behind a popup. Where colours cannot be mixed, the terminal dims them.
    pub fn backdrop(&self, buf: &mut Buffer, theme: &Theme) {
        if theme.flat() {
            for cell in &mut buf.content {
                cell.modifier.insert(Modifier::DIM);
            }
            return;
        }
        let (to, most) = if theme.light() { (Color::Rgb(60, 70, 68), 0.45) } else { (mix(theme.bg, Color::Rgb(0, 0, 0), 0.7), 0.6) };
        let t = most * ease(self.popup);
        for cell in &mut buf.content {
            cell.fg = mix(cell.fg, to, t);
            cell.bg = mix(cell.bg, to, t);
        }
    }

    /// Brings a popup's card up.
    pub fn popup(&self, buf: &mut Buffer, area: Rect) {
        rise(buf, area, ease(self.popup));
    }
}

/// Text at `t` of its own colour, the rest its ground's.
fn rise(buf: &mut Buffer, area: Rect, t: f32) {
    if t >= 1.0 {
        return;
    }
    for at in area.intersection(buf.area).positions() {
        let cell = &mut buf[at];
        // A QR code's black and white are not blended, and stay apart all the way.
        if let (Color::Rgb(..), Color::Rgb(..)) = (cell.fg, cell.bg) {
            cell.fg = mix(cell.bg, cell.fg, t);
        }
    }
}

fn ease(t: f32) -> f32 {
    1.0 - (1.0 - t).powi(3)
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn a_change_starts_a_movement_that_ends() {
        let mut motion = Motion::default();
        assert!(!motion.running());
        let mut shown = Shown { page: 1, ..Shown::default() };
        motion.step(shown, true, 0.0);
        assert!(motion.running());
        for _ in 0..20 {
            motion.step(shown, true, 0.016);
        }
        assert!(!motion.running());
        shown.popup = 2;
        motion.step(shown, true, 0.0);
        assert!(motion.running());
        // Closing one is not a movement: what it covered is simply there again.
        for _ in 0..20 {
            motion.step(shown, true, 0.016);
        }
        shown.popup = 0;
        motion.step(shown, true, 0.0);
        assert!(!motion.running());
    }

    #[test]
    fn nothing_moves_when_turned_off() {
        let mut motion = Motion::default();
        motion.step(Shown { page: 3, popup: 1, message: Some(Instant::now()) }, false, 0.0);
        assert!(!motion.running());
        // Turned off part way through, it is over at once.
        motion.step(Shown { page: 4, ..Shown::default() }, true, 0.0);
        assert!(motion.running());
        motion.step(Shown { page: 4, ..Shown::default() }, false, 0.0);
        assert!(!motion.running());
    }

    #[test]
    fn fading_leaves_a_codes_black_and_white_alone() {
        let area = Rect::new(0, 0, 1, 1);
        let mut buf = Buffer::empty(area);
        buf[(0, 0)].set_fg(Color::Indexed(16)).set_bg(Color::Indexed(231));
        rise(&mut buf, area, 0.0);
        assert_eq!((buf[(0, 0)].fg, buf[(0, 0)].bg), (Color::Indexed(16), Color::Indexed(231)));
    }
}
