use crate::api::response::ApiResponse;
use crate::db::models::Playlist;

pub fn list_playlists(playlists: &[Playlist]) -> ApiResponse<Vec<Playlist>> {
    ApiResponse::success(playlists.to_vec(), "Retrieved playlists successfully")
}

pub fn get_playlist_by_id(playlists: &[Playlist], id: &str) -> ApiResponse<Option<Playlist>> {
    let found = playlists.iter().find(|p| p.id == id).cloned();
    match found {
        Some(p) => ApiResponse::success(Some(p), "Playlist found"),
        None => ApiResponse::error("Playlist not found"),
    }
}
