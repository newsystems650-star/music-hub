package com.example.musichub.data.model

data class SystemNodeStatus(
    val id: String,
    val name: String,
    val category: String, // "CLIENT", "BACKEND", "NATIVE", "DATABASE"
    val version: String,
    val status: NodeHealthStatus,
    val latencyMs: Int,
    val uptimePercent: Float,
    val details: String
)

enum class NodeHealthStatus {
    HEALTHY,
    OPTIMAL,
    WARNING,
    UPDATING
}

data class EcosystemLibrary(
    val name: String,
    val ecosystem: String, // "Android", "Go", "Rust", "Web", "DB"
    val currentVersion: String,
    val latestVersion: String,
    val securityStatus: String, // "SECURE_GOOGLE_VERIFIED", "UP_TO_DATE"
    val license: String
)

data class LiveMetricSummary(
    val totalTenants: Int,
    val activeUsers: Int,
    val activeStreams: Int,
    val drmEncryptionsCount: Long,
    val cpuUsagePercent: Float,
    val ramUsagePercent: Float,
    val dbConnectionsActive: Int,
    val bandwidthMbps: Float
)

data class SoftwareRelease(
    val version: String,
    val releaseDate: String,
    val channel: String, // "STABLE", "LTS", "CANARY"
    val changelog: List<String>,
    val isCurrent: Boolean
)
