package auth

import (
	"crypto/rsa"
	"encoding/json"
	"errors"
	"fmt"
	"net/http"
	"time"

	"github.com/alonso/music-hub-engine/pkg/models"
)

type GoogleVerifier struct {
	client *http.Client
}

func NewGoogleVerifier() *GoogleVerifier {
	return &GoogleVerifier{
		client: &http.Client{Timeout: 10 * time.Second},
	}
}

// VerifyGoogleToken validates Google ID tokens against Google's tokeninfo endpoint
func (v *GoogleVerifier) VerifyGoogleToken(idToken string) (*models.GoogleClaims, error) {
	if idToken == "" {
		return nil, errors.New("empty id token")
	}

	url := fmt.Sprintf("https://oauth2.googleapis.com/tokeninfo?id_token=%s", idToken)
	resp, err := v.client.Get(url)
	if err != nil {
		return nil, fmt.Errorf("failed to contact google oauth endpoint: %w", err)
	}
	defer resp.Body.Close()

	if resp.StatusCode != http.StatusOK {
		return nil, fmt.Errorf("google token verification failed with status: %d", resp.StatusCode)
	}

	var claims models.GoogleClaims
	if err := json.NewDecoder(resp.Body).Decode(&claims); err != nil {
		return nil, fmt.Errorf("failed to decode google claims: %w", err)
	}

	return &claims, nil
}
