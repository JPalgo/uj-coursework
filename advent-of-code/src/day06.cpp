#include <array>
#include <istream>
#include <stdexcept>
#include <string>

#include "days.hpp"

namespace aoc::day06 {

long long markerEnd(const std::string& signal, std::size_t length) {
    if (length == 0) {
        throw std::invalid_argument("marker length must be positive");
    }
    // Sliding window of the last `length` characters with a per-character counter; `duplicates` is the number
    // of characters that occur more than once inside the window. O(n): no rescanning of the window.
    std::array<int, 256> counts{};
    std::size_t duplicates = 0;
    for (std::size_t i = 0; i < signal.size(); ++i) {
        if (++counts[static_cast<unsigned char>(signal[i])] == 2) {
            ++duplicates;
        }
        if (i >= length) {
            if (--counts[static_cast<unsigned char>(signal[i - length])] == 1) {
                --duplicates;
            }
        }
        if (i + 1 >= length && duplicates == 0) {
            return static_cast<long long>(i + 1);
        }
    }
    throw std::runtime_error("day 6: no marker of " + std::to_string(length) + " distinct characters");
}

namespace {

std::string readSignal(std::istream& in) {
    std::string line;
    if (!std::getline(in, line)) {
        throw std::runtime_error("day 6: empty input");
    }
    while (!line.empty() && (line.back() == '\r' || line.back() == ' ')) {
        line.pop_back();
    }
    return line;
}

}  // namespace

long long part1(std::istream& in) {
    return markerEnd(readSignal(in), 4);
}

long long part2(std::istream& in) {
    return markerEnd(readSignal(in), 14);
}

}  // namespace aoc::day06
