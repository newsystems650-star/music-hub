use serde::{Deserialize, Serialize};

#[derive(Debug, Clone, Serialize, Deserialize)]
pub struct Song {
    pub id: String,
    pub title: String,
    pub artist: String,
    pub album: String,
    pub duration_seconds: u32,
    pub audio_url: String,
    pub local_file_path: Option<String>,
    pub genre: String,
    pub bitrate_kbps: u32,
    pub file_size_bytes: u64,
    pub is_downloaded: bool,
    pub is_favorite: bool,
}

#[derive(Debug, Clone, Serialize, Deserialize)]
pub struct Playlist {
    pub id: String,
    pub title: String,
    pub description: String,
    pub song_ids: Vec<String>,
    pub created_at: u64,
}
