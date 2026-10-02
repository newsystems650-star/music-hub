use std::fmt;

#[derive(Debug)]
pub enum AppError {
    NotFound(String),
    DatabaseError(String),
    AuthError(String),
    DownloadError(String),
    AudioPlayerError(String),
    ValidationError(String),
}

impl fmt::Display for AppError {
    fn fmt(&self, f: &mut fmt::Formatter<'_>) -> fmt::Result {
        match self {
            AppError::NotFound(msg) => write!(f, "Not Found: {}", msg),
            AppError::DatabaseError(msg) => write!(f, "Database Error: {}", msg),
            AppError::AuthError(msg) => write!(f, "Authentication Error: {}", msg),
            AppError::DownloadError(msg) => write!(f, "Download Error: {}", msg),
            AppError::AudioPlayerError(msg) => write!(f, "Audio Player Error: {}", msg),
            AppError::ValidationError(msg) => write!(f, "Validation Error: {}", msg),
        }
    }
}

impl std::error::Error for AppError {}
