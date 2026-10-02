use crate::api::response::ApiResponse;
use crate::db::models::Song;
use crate::player::queue::PlaybackQueue;

pub fn get_current_queue(queue: &PlaybackQueue) -> ApiResponse<Vec<Song>> {
    ApiResponse::success(queue.songs.clone(), "Current queue retrieved")
}

pub fn add_song_to_queue(queue: &mut PlaybackQueue, song: Song) -> ApiResponse<usize> {
    queue.songs.push(song);
    ApiResponse::success(queue.songs.len(), "Song added to queue")
}
