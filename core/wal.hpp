#pragma once
#include <string>
#include <fstream>
#include <vector>
#include <mutex>
#include <cstdint>

namespace niccore {

struct WalRecord {
    uint64_t sequence_id;
    uint64_t timestamp_ns;
    std::string topic;
    std::string payload;
};

class WriteAheadLog {
public:
    explicit WriteAheadLog(const std::string& filepath) : filepath_(filepath), sequence_counter_(0) {}

    bool Append(const std::string& topic, const std::string& payload) {
        std::lock_guard<std::mutex> lock(mutex_);
        std::ofstream file(filepath_, std::ios::app | std::ios::binary);
        if (!file.is_open()) return false;

        uint64_t seq = ++sequence_counter_;
        uint32_t topic_len = static_cast<uint32_t>(topic.size());
        uint32_t payload_len = static_cast<uint32_t>(payload.size());

        file.write(reinterpret_cast<const char*>(&seq), sizeof(seq));
        file.write(reinterpret_cast<const char*>(&topic_len), sizeof(topic_len));
        file.write(topic.data(), topic_len);
        file.write(reinterpret_cast<const char*>(&payload_len), sizeof(payload_len));
        file.write(payload.data(), payload_len);
        file.flush();
        return true;
    }

private:
    std::string filepath_;
    uint64_t sequence_counter_;
    std::mutex mutex_;
};

} // namespace niccore
