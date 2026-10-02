use crate::api::response::ApiResponse;
use crate::db::models::{SearchQuery, SearchResults, Song};

pub fn search_songs(songs: &[Song], query: &SearchQuery) -> ApiResponse<SearchResults<Song>> {
    let q = query.query.to_lowercase();
    let filtered: Vec<Song> = songs
        .iter()
        .filter(|s| {
            let matches_query = q.is_empty()
                || s.title.to_lowercase().contains(&q)
                || s.artist.to_lowercase().contains(&q)
                || s.album.to_lowercase().contains(&q);
            let matches_genre = match &query.genre {
                Some(g) => s.genre.eq_ignore_ascii_case(g),
                None => true,
            };
            let matches_download = !query.only_downloaded || s.is_downloaded;

            matches_query && matches_genre && matches_download
        })
        .cloned()
        .collect();

    let total = filtered.len();
    let paged: Vec<Song> = filtered
        .into_iter()
        .skip(query.offset)
        .take(if query.limit > 0 { query.limit } else { 20 })
        .collect();

    ApiResponse::success(
        SearchResults {
            total,
            items: paged,
        },
        "Search completed",
    )
}
