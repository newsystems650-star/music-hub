package models

import "time"

type Track struct {
	ID              string    `json:"id"`
	TenantID        string    `json:"tenant_id"`
	CreatorID       string    `json:"creator_id"`
	Title           string    `json:"title"`
	Artist          string    `json:"artist"`
	Album           string    `json:"album"`
	DurationSeconds int       `json:"duration_seconds"`
	AudioURL        string    `json:"audio_url"`
	ISRCCode        string    `json:"isrc_code"`
	BitrateKbps     int       `json:"bitrate_kbps"`
	AudioSha256     string    `json:"audio_sha256"`
	CreatedAt       time.Time `json:"created_at"`
}

type CopyrightLicense struct {
	ID                  string    `json:"id"`
	TenantID            string    `json:"tenant_id"`
	TrackID             string    `json:"track_id"`
	HolderName          string    `json:"holder_name"`
	OwnerEmail          string    `json:"owner_email"`
	LicenseType         string    `json:"license_type"`
	SignatureHash       string    `json:"signature_hash"`
	WatermarkDRMEnabled bool      `json:"watermark_drm_enabled"`
	IssuedAt            time.Time `json:"issued_at"`
}

type GoogleClaims struct {
	Sub           string `json:"sub"`
	Email         string `json:"email"`
	EmailVerified bool   `json:"email_verified"`
	Name          string `json:"name"`
	Picture       string `json:"picture"`
}
