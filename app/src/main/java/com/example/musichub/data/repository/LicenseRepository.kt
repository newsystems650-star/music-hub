package com.example.musichub.data.repository

import com.example.musichub.data.model.CopyrightLicense
import com.example.musichub.data.model.LicenseType
import com.example.musichub.data.model.SaaSTier
import com.example.musichub.data.model.UserSaaSProfile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.security.MessageDigest
import java.util.UUID

class LicenseRepository {

    private val _userProfile = MutableStateFlow(
        UserSaaSProfile(
            userId = "usr_google_893041",
            displayName = "Alonso (niccore)",
            email = "alonso@niccore.dev",
            companyName = "Niccore Audio Labs",
            tier = SaaSTier.PRO_CREATOR,
            googleAuthVerified = true,
            totalLicensesOwned = 8,
            monthlyStreamingCredits = 500_000L
        )
    )
    val userProfile: StateFlow<UserSaaSProfile> = _userProfile.asStateFlow()

    private val _licenses = MutableStateFlow<List<CopyrightLicense>>(emptyList())
    val licenses: StateFlow<List<CopyrightLicense>> = _licenses.asStateFlow()

    init {
        initDefaultLicenses()
    }

    private fun initDefaultLicenses() {
        val initial = listOf(
            createCertificate(
                trackId = "song_synthwave_01",
                title = "Neon Skyline",
                artist = "RetroWave Pulse",
                holder = "Alonso / Niccore Audio Labs",
                email = "alonso@niccore.dev",
                isrc = "US-NC2-26-00101",
                type = LicenseType.ALL_RIGHTS_RESERVED
            ),
            createCertificate(
                trackId = "song_cyber_03",
                title = "Neural Overdrive",
                artist = "Kavinsky Matrix",
                holder = "Alonso / Niccore Audio Labs",
                email = "alonso@niccore.dev",
                isrc = "US-NC2-26-00102",
                type = LicenseType.COMMERCIAL_SYNC_LICENSE
            ),
            createCertificate(
                trackId = "song_lofi_02",
                title = "Midnight Coffee",
                artist = "ChillHop Collective",
                holder = "Alonso / Niccore Audio Labs",
                email = "alonso@niccore.dev",
                isrc = "US-NC2-26-00103",
                type = LicenseType.ALL_RIGHTS_RESERVED
            )
        )
        _licenses.value = initial
    }

    fun registerTrackCopyright(
        trackId: String,
        title: String,
        artist: String,
        licenseType: LicenseType
    ): CopyrightLicense {
        val profile = _userProfile.value
        val cert = createCertificate(
            trackId = trackId,
            title = title,
            artist = artist,
            holder = profile.displayName,
            email = profile.email,
            isrc = "US-NC2-26-%05d".format((100..9999).random()),
            type = licenseType
        )
        _licenses.value = listOf(cert) + _licenses.value
        _userProfile.value = profile.copy(totalLicensesOwned = profile.totalLicensesOwned + 1)
        return cert
    }

    fun upgradeTier(tier: SaaSTier) {
        _userProfile.value = _userProfile.value.copy(tier = tier)
    }

    private fun createCertificate(
        trackId: String,
        title: String,
        artist: String,
        holder: String,
        email: String,
        isrc: String,
        type: LicenseType
    ): CopyrightLicense {
        val raw = "$trackId:$title:$artist:$holder:$email:$isrc:${System.currentTimeMillis()}"
        val md = MessageDigest.getInstance("SHA-256")
        val hash = md.digest(raw.toByteArray()).joinToString("") { "%02x".format(it) }

        return CopyrightLicense(
            id = "lic_${UUID.randomUUID().toString().take(10)}",
            trackId = trackId,
            title = title,
            artist = artist,
            copyrightHolder = holder,
            ownerEmail = email,
            isrcCode = isrc,
            registeredTimestamp = System.currentTimeMillis(),
            licenseType = type,
            saasTier = _userProfile.value.tier,
            signatureHash = hash,
            watermarkDrmEnabled = true
        )
    }
}
