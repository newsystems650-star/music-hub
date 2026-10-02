package com.example.musichub.data.repository

import com.example.musichub.data.model.EcosystemLibrary
import com.example.musichub.data.model.LiveMetricSummary
import com.example.musichub.data.model.NodeHealthStatus
import com.example.musichub.data.model.SoftwareRelease
import com.example.musichub.data.model.SystemNodeStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class EcosystemRepository {

    private val _metrics = MutableStateFlow(
        LiveMetricSummary(
            totalTenants = 24,
            activeUsers = 1_842,
            activeStreams = 428,
            drmEncryptionsCount = 142_890L,
            cpuUsagePercent = 23.4f,
            ramUsagePercent = 41.2f,
            dbConnectionsActive = 18,
            bandwidthMbps = 64.8f
        )
    )
    val metrics: StateFlow<LiveMetricSummary> = _metrics.asStateFlow()

    private val _nodes = MutableStateFlow<List<SystemNodeStatus>>(
        listOf(
            SystemNodeStatus(
                id = "node_android",
                name = "Android Mobile Client",
                category = "CLIENT",
                version = "v2.4.0 (Kotlin Compose)",
                status = NodeHealthStatus.HEALTHY,
                latencyMs = 12,
                uptimePercent = 99.98f,
                details = "Native Jetpack Compose M3 • AudioSynthesizer 44.1kHz • Equalizer 5-Band"
            ),
            SystemNodeStatus(
                id = "node_web",
                name = "Web SaaS Portal",
                category = "CLIENT",
                version = "v1.0.0 (React 18 + Vite)",
                status = NodeHealthStatus.HEALTHY,
                latencyMs = 24,
                uptimePercent = 99.95f,
                details = "Multi-Tenant Workspace • Google OAuth 2.0 Auth • DRM Vault UI"
            ),
            SystemNodeStatus(
                id = "node_go",
                name = "Go Audio Streaming Server",
                category = "BACKEND",
                version = "v2.4.0 (Go 1.21 Gin)",
                status = NodeHealthStatus.OPTIMAL,
                latencyMs = 8,
                uptimePercent = 99.99f,
                details = "Google Tokeninfo Verifier • 19kHz Spread Spectrum Inaudible Watermarking"
            ),
            SystemNodeStatus(
                id = "node_rust",
                name = "Rust / C++ Engine Core",
                category = "NATIVE",
                version = "v1.8.0 (niccore)",
                status = NodeHealthStatus.OPTIMAL,
                latencyMs = 2,
                uptimePercent = 100.0f,
                details = "WAL Append Log • SafeQueue Multi-threaded • Biquad IIR Peaking Filter"
            ),
            SystemNodeStatus(
                id = "node_db",
                name = "PostgreSQL 16 Multi-Tenant DB",
                category = "DATABASE",
                version = "16.2-alpine (Prisma 5)",
                status = NodeHealthStatus.HEALTHY,
                latencyMs = 5,
                uptimePercent = 99.99f,
                details = "Tenant Isolation Schema • Cascading Deletes • 20260402 Initial Migration"
            ),
            SystemNodeStatus(
                id = "node_redis",
                name = "Redis 7 In-Memory Cache",
                category = "CACHE",
                version = "7.2-alpine",
                status = NodeHealthStatus.HEALTHY,
                latencyMs = 1,
                uptimePercent = 99.99f,
                details = "Session Store • DRM Token Cache • Hit Rate: 98.4%"
            )
        )
    )
    val nodes: StateFlow<List<SystemNodeStatus>> = _nodes.asStateFlow()

    private val _libraries = MutableStateFlow<List<EcosystemLibrary>>(
        listOf(
            EcosystemLibrary("androidx.compose.ui", "Android", "1.7.0", "1.7.0", "SECURE_GOOGLE_VERIFIED", "Apache 2.0"),
            EcosystemLibrary("com.google.android.gms:auth", "Android", "21.2.0", "21.2.0", "SECURE_GOOGLE_VERIFIED", "Google Proprietary"),
            EcosystemLibrary("github.com/golang-jwt/jwt", "Go", "v5.2.0", "v5.2.0", "SECURE_GOOGLE_VERIFIED", "MIT"),
            EcosystemLibrary("github.com/google/uuid", "Go", "v1.6.0", "v1.6.0", "SECURE_GOOGLE_VERIFIED", "BSD 3-Clause"),
            EcosystemLibrary("serde / serde_json", "Rust", "1.0.198", "1.0.198", "SECURE_GOOGLE_VERIFIED", "Apache / MIT"),
            EcosystemLibrary("@prisma/client", "Web/Node", "5.11.0", "5.11.0", "SECURE_GOOGLE_VERIFIED", "Apache 2.0"),
            EcosystemLibrary("react / react-dom", "Web", "18.2.0", "18.2.0", "SECURE_GOOGLE_VERIFIED", "MIT")
        )
    )
    val libraries: StateFlow<List<EcosystemLibrary>> = _libraries.asStateFlow()

    private val _releases = MutableStateFlow<List<SoftwareRelease>>(
        listOf(
            SoftwareRelease(
                version = "v2.4.0 (Latest)",
                releaseDate = "Oct 2026",
                channel = "STABLE",
                changelog = listOf(
                    "Unified Ops Master Dashboard with real-time telemetry",
                    "Google Identity Services with Credential Manager validation",
                    "Inaudible 18kHz-20kHz spread-spectrum DRM audio watermarking",
                    "Multi-tenant PostgreSQL schema with complete Prisma migrations",
                    "Go & Rust native audio engine co-processing"
                ),
                isCurrent = true
            ),
            SoftwareRelease(
                version = "v2.3.5",
                releaseDate = "Sep 2026",
                channel = "LTS",
                changelog = listOf(
                    "Initial audio playback engine with 5-band equalizer",
                    "Offline downloads with synthesized waveform cache"
                ),
                isCurrent = false
            )
        )
    )
    val releases: StateFlow<List<SoftwareRelease>> = _releases.asStateFlow()

    private val _isCheckingUpdates = MutableStateFlow(false)
    val isCheckingUpdates: StateFlow<Boolean> = _isCheckingUpdates.asStateFlow()

    fun triggerOtaHealthCheck() {
        _isCheckingUpdates.value = true
        _metrics.value = _metrics.value.copy(
            activeUsers = _metrics.value.activeUsers + (1..5).random(),
            activeStreams = _metrics.value.activeStreams + (1..3).random(),
            cpuUsagePercent = (18..28).random().toFloat()
        )
        _isCheckingUpdates.value = false
    }
}
