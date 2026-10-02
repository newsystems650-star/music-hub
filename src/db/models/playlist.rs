use serde::{Deserialize, Serialize};

#[derive(Debug, Clone, Serialize, Deserialize)]
pub struct Playlist {
    pub id: String,
    pub user_id: String,
    pub title: String,
    pub description: String,
    pub song_ids: Vec<String>,
    pub created_at: u64,
    pub updated_at: u64,
}
