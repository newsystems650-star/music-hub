#include <vector>
#include <cmath>
#include <cstdint>
#include <string>

namespace niccore {

class AudioDspEngine {
public:
    static void ApplyBiquadPeakingEq(std::vector<float>& samples, float sampleRate, float centerFreq, float gainDb, float Q) {
        float A = std::pow(10.0f, gainDb / 40.0f);
        float w0 = 2.0f * M_PI * centerFreq / sampleRate;
        float alpha = std::sin(w0) / (2.0f * Q);

        float b0 = 1.0f + alpha * A;
        float b1 = -2.0f * std::cos(w0);
        float b2 = 1.0f - alpha * A;
        float a0 = 1.0f + alpha / A;
        float a1 = -2.0f * std::cos(w0);
        float a2 = 1.0f - alpha / A;

        float x1 = 0, x2 = 0, y1 = 0, y2 = 0;

        for (size_t i = 0; i < samples.size(); ++i) {
            float x0 = samples[i];
            float y0 = (b0 / a0) * x0 + (b1 / a0) * x1 + (b2 / a0) * x2 - (a1 / a0) * y1 - (a2 / a0) * y2;
            x2 = x1; x1 = x0;
            y2 = y1; y1 = y0;
            samples[i] = y0;
        }
    }
};

} // namespace niccore
