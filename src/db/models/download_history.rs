use serde::{Deserialize, Serialize};

#[derive(Debug, Clone, Serialize, Deserialize)]
pub enum DownloadStatus {
    Queued,
    Downloading,
    Completed,
    Failed,
}

#[derive(Debug, Clone, Serialize, Deserialize)]
pub struct DownloadRecord {
    pub id: String,
    pub user_id: String,
    pub song_id: String,
    pub status: DownloadStatus,
    pub file_path: Option<String>,
    pub downloaded_bytes: u64,
    pub total_bytes: u64,
    pub timestamp: u64,
}
