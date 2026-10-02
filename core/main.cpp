#include <iostream>
#include <memory>
#include "wal.hpp"
#include "queue.hpp"

int main() {
    std::cout << "[niccore] Audio Engine & SaaS Core Initializing..." << std::endl;
    
    niccore::WriteAheadLog wal("niccore_events.wal");
    wal.Append("audit.system", R"({"status":"started","engine":"niccore_native"})");

    niccore::SafeQueue<std::string> audio_queue;
    audio_queue.Push("track_synthwave_01.flac");

    std::cout << "[niccore] Queue Depth: " << audio_queue.Size() << std::endl;
    std::cout << "[niccore] Ready for High-Fidelity Audio Processing." << std::endl;
    return 0;
}
