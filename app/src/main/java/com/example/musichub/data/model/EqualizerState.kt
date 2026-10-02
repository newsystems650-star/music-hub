package com.example.musichub.data.model

data class EqualizerBand(
    val frequencyLabel: String,
    val centerFreqHz: Int,
    val gainDb: Float // -12dB to +12dB
)

data class EqualizerState(
    val isEnabled: Boolean = true,
    val selectedPreset: String = "Electronic",
    val bands: List<EqualizerBand> = defaultBands(),
    val bassBoostLevel: Float = 0.65f, // 0.0 to 1.0
    val virtualizerLevel: Float = 0.40f, // 0.0 to 1.0
    val reverbPreset: String = "Studio Room"
) {
    companion object {
        fun defaultBands(): List<EqualizerBand> = listOf(
            EqualizerBand("60 Hz", 60, 4.0f),
            EqualizerBand("230 Hz", 230, 2.5f),
            EqualizerBand("910 Hz", 910, -1.0f),
            EqualizerBand("3.6 kHz", 3600, 3.0f),
            EqualizerBand("14 kHz", 14000, 5.0f)
        )

        val PRESETS = mapOf(
            "Flat" to listOf(0f, 0f, 0f, 0f, 0f),
            "Bass Boost" to listOf(8f, 5f, 1f, 0f, 0f),
            "Electronic" to listOf(5f, 3f, -1f, 2f, 4f),
            "Rock" to listOf(4f, 2f, -2f, 3f, 5f),
            "Vocal Boost" to listOf(-2f, 1f, 5f, 3f, 1f),
            "Lofi Chill" to listOf(3f, 4f, 0f, -3f, -5f),
            "Acoustic" to listOf(3f, 1f, 2f, 3f, 4f)
        )
    }
}
