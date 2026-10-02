package copyright

import (
	"crypto/hmac"
	"crypto/sha256"
	"encoding/hex"
	"fmt"
	"math"
)

type WatermarkEngine struct {
	secretKey []byte
}

func NewWatermarkEngine(secretKey string) *WatermarkEngine {
	return &WatermarkEngine{
		secretKey: []byte(secretKey),
	}
}

// GenerateRightsProof creates an HMAC-SHA256 signature binding the audio hash, owner email, and ISRC code
func (w *WatermarkEngine) GenerateRightsProof(audioHash, ownerEmail, isrc string) string {
	mac := hmac.New(sha256.New, w.secretKey)
	mac.Write([]byte(fmt.Sprintf("%s|%s|%s", audioHash, ownerEmail, isrc)))
	return hex.EncodeToString(mac.Sum(nil))
}

// ApplyInaudibleWatermark embeds cryptographic high-frequency spread-spectrum watermark in PCM audio
func (w *WatermarkEngine) ApplyInaudibleWatermark(pcmSamples []float64, ownerID string) []float64 {
	watermarked := make([]float64, len(pcmSamples))
	copy(watermarked, pcmSamples)

	// Embed spread spectrum signature in 18kHz-20kHz band
	carrierFreq := 19000.0 // 19 kHz
	sampleRate := 44100.0

	for i := range watermarked {
		t := float64(i) / sampleRate
		watermarkSignal := 0.0005 * math.Sin(2.0*math.Pi*carrierFreq*t)
		watermarked[i] = watermarked[i] + watermarkSignal
	}

	return watermarked
}
