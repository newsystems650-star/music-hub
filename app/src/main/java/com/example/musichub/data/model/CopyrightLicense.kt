package com.example.musichub.data.model

data class CopyrightLicense(
    val id: String,
    val trackId: String,
    val title: String,
    val artist: String,
    val copyrightHolder: String,
    val ownerEmail: String,
    val isrcCode: String,
    val registeredTimestamp: Long,
    val licenseType: LicenseType = LicenseType.ALL_RIGHTS_RESERVED,
    val saasTier: SaaSTier = SaaSTier.PRO_CREATOR,
    val signatureHash: String = "",
    val watermarkDrmEnabled: Boolean = true
)

enum class LicenseType {
    ALL_RIGHTS_RESERVED,
    CREATIVE_COMMONS_BY_SA,
    COMMERCIAL_SYNC_LICENSE,
    EXCLUSIVE_ENTERPRISE_BROADCAST
}

enum class SaaSTier {
    COMMUNITY_FREE,
    PRO_CREATOR,
    ENTERPRISE_STUDIO
}

data class UserSaaSProfile(
    val userId: String,
    val displayName: String,
    val email: String,
    val companyName: String,
    val tier: SaaSTier = SaaSTier.PRO_CREATOR,
    val googleAuthVerified: Boolean = true,
    val totalLicensesOwned: Int = 12,
    val monthlyStreamingCredits: Long = 100_000L,
    val apiAccessKey: String = "mhub_live_sec_89dfa19280b1"
)
