#pragma once
#include <deque>
#include <mutex>
#include <condition_variable>
#include <optional>

namespace niccore {

template <typename T>
class SafeQueue {
public:
    void Push(T item) {
        std::lock_guard<std::mutex> lock(mutex_);
        queue_.push_back(std::move(item));
        cv_.notify_one();
    }

    std::optional<T> Pop() {
        std::lock_guard<std::mutex> lock(mutex_);
        if (queue_.empty()) return std::nullopt;
        T val = std::move(queue_.front());
        queue_.pop_front();
        return val;
    }

    size_t Size() const {
        std::lock_guard<std::mutex> lock(mutex_);
        return queue_.size();
    }

private:
    mutable std::mutex mutex_;
    std::deque<T> queue_;
    std::condition_variable cv_;
};

} // namespace niccore
