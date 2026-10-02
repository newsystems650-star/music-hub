package com.example.musichub.data.audio

import com.example.musichub.data.model.SynthStyle
import java.io.File
import java.io.FileOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

object AudioSynthesizer {

    private const val SAMPLE_RATE = 22050 // 22.05kHz for quick generation and crisp playback
    private const val CHANNELS = 2 // Stereo

    fun generateSongWavFile(
        outputFile: File,
        style: SynthStyle,
        durationSeconds: Int = 30,
        onProgress: (Float) -> Unit = {}
    ): File {
        if (outputFile.exists() && outputFile.length() > 44) {
            onProgress(1f)
            return outputFile
        }

        outputFile.parentFile?.mkdirs()
        val totalSamples = SAMPLE_RATE * durationSeconds
        val bytesPerSample = 2 // 16-bit
        val dataSize = totalSamples * CHANNELS * bytesPerSample

        FileOutputStream(outputFile).use { fos ->
            // Write standard WAV header
            writeWavHeader(fos, dataSize, SAMPLE_RATE, CHANNELS)

            val bufferSize = 4096
            val byteBuffer = ByteBuffer.allocate(bufferSize * CHANNELS * bytesPerSample)
            byteBuffer.order(ByteOrder.LITTLE_ENDIAN)

            var sampleIndex = 0
            while (sampleIndex < totalSamples) {
                byteBuffer.clear()
                val batchCount = minOf(bufferSize, totalSamples - sampleIndex)

                for (i in 0 until batchCount) {
                    val t = (sampleIndex + i).toDouble() / SAMPLE_RATE
                    val (left, right) = renderStereoSample(t, style)

                    val leftShort = (left.coerceIn(-1.0, 1.0) * 32767.0).toInt().toShort()
                    val rightShort = (right.coerceIn(-1.0, 1.0) * 32767.0).toInt().toShort()

                    byteBuffer.putShort(leftShort)
                    byteBuffer.putShort(rightShort)
                }

                fos.write(byteBuffer.array(), 0, batchCount * CHANNELS * bytesPerSample)
                sampleIndex += batchCount

                if (sampleIndex % (SAMPLE_RATE) == 0) {
                    onProgress(sampleIndex.toFloat() / totalSamples.toFloat())
                }
            }
        }

        onProgress(1.0f)
        return outputFile
    }

    private fun renderStereoSample(t: Double, style: SynthStyle): Pair<Double, Double> {
        return when (style) {
            SynthStyle.SYNTHWAVE -> {
                // 120 BPM: 0.5s per beat, 4 bars = 8s loop
                val chordIndex = ((t / 2.0).toInt()) % 4
                val chordFreqs = when (chordIndex) {
                    0 -> doubleArrayOf(220.0, 261.63, 329.63) // A minor
                    1 -> doubleArrayOf(174.61, 220.0, 261.63) // F major
                    2 -> doubleArrayOf(261.63, 329.63, 392.0) // C major
                    else -> doubleArrayOf(196.0, 246.94, 293.66) // G major
                }

                // Arpeggio 16th notes: 8 notes per 2s
                val arpIndex = ((t * 4.0).toInt()) % chordFreqs.size
                val arpFreq = chordFreqs[arpIndex] * 2.0 // Octave higher
                val arpEnv = exp(-4.0 * (t % 0.25))
                val arpWave = (sin(2 * PI * arpFreq * t) + 0.5 * sin(4 * PI * arpFreq * t)) * arpEnv * 0.35

                // Bassline 8th notes
                val bassFreq = chordFreqs[0] / 2.0
                val bassEnv = exp(-3.0 * (t % 0.5))
                val bassWave = (sin(2 * PI * bassFreq * t) + 0.3 * sin(6 * PI * bassFreq * t)) * bassEnv * 0.4

                // Pad
                var pad = 0.0
                for (f in chordFreqs) {
                    pad += sin(2 * PI * f * t) * 0.08
                }

                val left = (arpWave * 0.8 + bassWave * 0.6 + pad * 0.5)
                val right = (arpWave * 0.5 + bassWave * 0.6 + pad * 0.8)
                Pair(left, right)
            }
            SynthStyle.LOFI_CHILL -> {
                // 80 BPM, relaxed warm chords
                val chordIndex = ((t / 3.0).toInt()) % 4
                val chordFreqs = when (chordIndex) {
                    0 -> doubleArrayOf(164.81, 196.0, 246.94, 293.66) // Em7
                    1 -> doubleArrayOf(146.83, 174.61, 220.0, 261.63) // Dm7
                    2 -> doubleArrayOf(130.81, 164.81, 196.0, 246.94) // Cmaj7
                    else -> doubleArrayOf(123.47, 155.56, 185.0, 220.0) // B7
                }

                var pad = 0.0
                for (f in chordFreqs) {
                    pad += (sin(2 * PI * f * t) + 0.2 * sin(4 * PI * f * t)) * 0.12
                }

                // Gentle vinyl hiss / soft rhythmic kick
                val kickT = t % 1.5
                val kick = if (kickT < 0.2) sin(2 * PI * 60.0 * (1.0 - kickT * 4.0) * kickT) * exp(-10.0 * kickT) * 0.3 else 0.0

                Pair(pad + kick, pad * 0.9 + kick)
            }
            SynthStyle.CYBERPUNK -> {
                // High energy pulsing bass
                val bassEnv = (t % 0.25) / 0.25
                val bassFreq = 65.41 // C2
                val dist = sin(2 * PI * bassFreq * t) * 1.5
                val clippedBass = dist.coerceIn(-0.8, 0.8) * (1.0 - bassEnv) * 0.45

                // Neon lead stab
                val leadT = t % 1.0
                val leadFreq = if (t % 2.0 < 1.0) 523.25 else 587.33
                val lead = sin(2 * PI * leadFreq * t) * exp(-5.0 * leadT) * 0.3

                Pair(clippedBass + lead * 0.8, clippedBass + lead * 0.3)
            }
            SynthStyle.ACOUSTIC -> {
                // Fingerstyle acoustic simulation
                val noteTime = t % 0.4
                val noteIndex = ((t / 0.4).toInt()) % 6
                val freqs = doubleArrayOf(196.0, 246.94, 293.66, 392.0, 293.66, 246.94)
                val f = freqs[noteIndex]
                val pluck = (sin(2 * PI * f * t) + 0.4 * sin(4 * PI * f * t) + 0.2 * sin(6 * PI * f * t)) * exp(-6.0 * noteTime) * 0.45
                Pair(pluck, pluck * 0.95)
            }
            SynthStyle.PIANO_AMBIENT -> {
                val chordIndex = ((t / 4.0).toInt()) % 4
                val chordFreqs = when (chordIndex) {
                    0 -> doubleArrayOf(261.63, 329.63, 392.0, 493.88) // Cmaj7
                    1 -> doubleArrayOf(220.0, 261.63, 329.63, 392.0)  // Am7
                    2 -> doubleArrayOf(174.61, 220.0, 261.63, 329.63) // Fmaj7
                    else -> doubleArrayOf(196.0, 246.94, 293.66, 392.0) // G
                }
                var tone = 0.0
                for (f in chordFreqs) {
                    val decay = exp(-1.5 * (t % 4.0))
                    tone += sin(2 * PI * f * t) * decay * 0.15
                }
                Pair(tone, tone)
            }
            SynthStyle.ELECTRONIC_DANCE -> {
                val beat = t % 0.5
                val kick = if (beat < 0.15) sin(2 * PI * (120.0 - beat * 400.0) * beat) * exp(-12.0 * beat) * 0.5 else 0.0
                val chord = sin(2 * PI * 440.0 * t) * (if (beat > 0.25) 0.25 else 0.05)
                Pair(kick + chord, kick + chord)
            }
        }
    }

    private fun writeWavHeader(out: FileOutputStream, dataSize: Int, sampleRate: Int, channels: Int) {
        val totalDataLen = dataSize + 36
        val byteRate = sampleRate * channels * 2

        val header = ByteArray(44)
        header[0] = 'R'.code.toByte()
        header[1] = 'I'.code.toByte()
        header[2] = 'F'.code.toByte()
        header[3] = 'F'.code.toByte()
        header[4] = (totalDataLen and 0xff).toByte()
        header[5] = (totalDataLen shr 8 and 0xff).toByte()
        header[6] = (totalDataLen shr 16 and 0xff).toByte()
        header[7] = (totalDataLen shr 24 and 0xff).toByte()
        header[8] = 'W'.code.toByte()
        header[9] = 'A'.code.toByte()
        header[10] = 'V'.code.toByte()
        header[11] = 'E'.code.toByte()
        header[12] = 'f'.code.toByte()
        header[13] = 'm'.code.toByte()
        header[14] = 't'.code.toByte()
        header[15] = ' '.code.toByte()
        header[16] = 16 // 16 for PCM format
        header[17] = 0
        header[18] = 0
        header[19] = 0
        header[20] = 1 // Format = 1 (PCM)
        header[21] = 0
        header[22] = channels.toByte()
        header[23] = 0
        header[24] = (sampleRate and 0xff).toByte()
        header[25] = (sampleRate shr 8 and 0xff).toByte()
        header[26] = (sampleRate shr 16 and 0xff).toByte()
        header[27] = (sampleRate shr 24 and 0xff).toByte()
        header[28] = (byteRate and 0xff).toByte()
        header[29] = (byteRate shr 8 and 0xff).toByte()
        header[30] = (byteRate shr 16 and 0xff).toByte()
        header[31] = (byteRate shr 24 and 0xff).toByte()
        header[32] = (channels * 2).toByte() // block align
        header[33] = 0
        header[34] = 16 // bits per sample
        header[35] = 0
        header[36] = 'd'.code.toByte()
        header[37] = 'a'.code.toByte()
        header[38] = 't'.code.toByte()
        header[39] = 'a'.code.toByte()
        header[40] = (dataSize and 0xff).toByte()
        header[41] = (dataSize shr 8 and 0xff).toByte()
        header[42] = (dataSize shr 16 and 0xff).toByte()
        header[43] = (dataSize shr 24 and 0xff).toByte()

        out.write(header, 0, 44)
    }
}
