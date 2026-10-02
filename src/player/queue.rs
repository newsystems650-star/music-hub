use crate::db::models::Song;

#[derive(Debug, Clone, PartialEq)]
pub enum RepeatMode {
    Off,
    All,
    One,
}

#[derive(Debug)]
pub struct PlaybackQueue {
    pub songs: Vec<Song>,
    pub current_index: Option<usize>,
    pub repeat_mode: RepeatMode,
    pub is_shuffle: bool,
    pub volume: f32,
    pub playback_speed: f32,
}

impl PlaybackQueue {
    pub fn new() -> Self {
        Self {
            songs: Vec::new(),
            current_index: None,
            repeat_mode: RepeatMode::All,
            is_shuffle: false,
            volume: 1.0,
            playback_speed: 1.0,
        }
    }

    pub fn current_song(&self) -> Option<&Song> {
        self.current_index.and_then(|idx| self.songs.get(idx))
    }

    pub fn next(&mut self) -> Option<&Song> {
        if self.songs.is_empty() {
            return None;
        }
        let next_idx = match self.current_index {
            Some(idx) => (idx + 1) % self.songs.len(),
            None => 0,
        };
        self.current_index = Some(next_idx);
        self.current_song()
    }

    pub fn previous(&mut self) -> Option<&Song> {
        if self.songs.is_empty() {
            return None;
        }
        let prev_idx = match self.current_index {
            Some(0) | None => self.songs.len() - 1,
            Some(idx) => idx - 1,
        };
        self.current_index = Some(prev_idx);
        self.current_song()
    }
}
