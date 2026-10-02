package main

import (
	"encoding/json"
	"fmt"
	"log"
	"net/http"
	"os"

	"github.com/alonso/music-hub-engine/pkg/auth"
	"github.com/alonso/music-hub-engine/pkg/copyright"
	"github.com/alonso/music-hub-engine/pkg/models"
	"github.com/alonso/music-hub-engine/pkg/ops"
)

func main() {
	port := os.Getenv("PORT")
	if port == "" {
		port = "8080"
	}

	googleVerifier := auth.NewGoogleVerifier()
	watermarkEngine := copyright.NewWatermarkEngine(os.Getenv("DRM_SECRET_KEY"))

	mux := http.NewServeMux()

	// Health Check
	mux.HandleFunc("/health", func(w http.ResponseWriter, r *http.Request) {
		w.Header().Set("Content-Type", "application/json")
		json.NewEncoder(w).Encode(map[string]string{
			"status":  "healthy",
			"engine":  "Go MusicHub Audio & SaaS Core",
			"version": "2.4.0",
		})
	})

	// Master Ops Telemetry (Single-Pane Metrics, Nodes, Versions)
	mux.HandleFunc("/api/v1/ops/telemetry", func(w http.ResponseWriter, r *http.Request) {
		w.Header().Set("Content-Type", "application/json")
		telemetry := ops.CollectEcosystemMetrics()
		json.NewEncoder(w).Encode(telemetry)
	})

	// Google Security Authentication
	mux.HandleFunc("/api/v1/auth/google", func(w http.ResponseWriter, r *http.Request) {
		if r.Method != http.MethodPost {
			http.Error(w, "Method not allowed", http.StatusMethodNotAllowed)
			return
		}

		var payload struct {
			IDToken string `json:"id_token"`
		}
		if err := json.NewDecoder(r.Body).Decode(&payload); err != nil {
			http.Error(w, "Bad request", http.StatusBadRequest)
			return
		}

		claims, err := googleVerifier.VerifyGoogleToken(payload.IDToken)
		if err != nil {
			http.Error(w, fmt.Sprintf("Authentication failed: %v", err), http.StatusUnauthorized)
			return
		}

		w.Header().Set("Content-Type", "application/json")
		json.NewEncoder(w).Encode(map[string]interface{}{
			"success": true,
			"user":    claims,
		})
	})

	// Copyright Rights Registration & DRM Certificate Generation
	mux.HandleFunc("/api/v1/copyright/register", func(w http.ResponseWriter, r *http.Request) {
		if r.Method != http.MethodPost {
			http.Error(w, "Method not allowed", http.StatusMethodNotAllowed)
			return
		}

		var req struct {
			TrackID    string `json:"track_id"`
			AudioHash  string `json:"audio_hash"`
			OwnerEmail string `json:"owner_email"`
			ISRC       string `json:"isrc"`
		}
		if err := json.NewDecoder(r.Body).Decode(&req); err != nil {
			http.Error(w, "Bad request", http.StatusBadRequest)
			return
		}

		proof := watermarkEngine.GenerateRightsProof(req.AudioHash, req.OwnerEmail, req.ISRC)

		w.Header().Set("Content-Type", "application/json")
		json.NewEncoder(w).Encode(map[string]interface{}{
			"success":          true,
			"signature_hash":   proof,
			"isrc":             req.ISRC,
			"copyright_status": "CERTIFIED_ACTIVE",
			"watermark_drm":    true,
		})
	})

	server := &http.Server{
		Addr:    ":" + port,
		Handler: mux,
	}

	log.Printf("🚀 Go MusicHub Audio & SaaS Core listening on port %s", port)
	if err := server.ListenAndServe(); err != nil && err != http.ErrServerClosed {
		log.Fatalf("Server error: %v", err)
	}
}
