use crate::api::response::ApiResponse;
use crate::db::models::Song;

pub fn list_songs(songs: &[Song]) -> ApiResponse<Vec<Song>> {
    ApiResponse::success(songs.to_vec(), "Retrieved songs successfully")
}

pub fn get_song_by_id(songs: &[Song], id: &str) -> ApiResponse<Option<Song>> {
    let found = songs.iter().find(|s| s.id == id).cloned();
    match found {
        Some(s) => ApiResponse::success(Some(s), "Song found"),
        None => ApiResponse::error("Song not found"),
    }
}
