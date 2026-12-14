#include <algorithm>
#include <functional>
#include <istream>
#include <stdexcept>
#include <string>
#include <vector>

#include "days.hpp"

namespace aoc::day01 {

namespace {

/// Splits the input at blank lines and returns the sum of each block.
std::vector<long long> groupSums(std::istream& in) {
    std::vector<long long> sums;
    long long current = 0;
    bool open = false;
    std::string line;
    while (std::getline(in, line)) {
        if (!line.empty() && line.back() == '\r') {
            line.pop_back();
        }
        if (line.empty()) {
            if (open) {
                sums.push_back(current);
                current = 0;
                open = false;
            }
            continue;
        }
        try {
            std::size_t used = 0;
            current += std::stoll(line, &used);
            if (used != line.size()) {
                throw std::invalid_argument("trailing characters");
            }
        } catch (const std::logic_error&) {
            throw std::runtime_error("day 1: not a number: '" + line + "'");
        }
        open = true;
    }
    if (open) {
        sums.push_back(current);
    }
    return sums;
}

}  // namespace

long long part1(std::istream& in) {
    const std::vector<long long> sums = groupSums(in);
    if (sums.empty()) {
        throw std::runtime_error("day 1: empty input");
    }
    return *std::max_element(sums.begin(), sums.end());
}

long long part2(std::istream& in) {
    std::vector<long long> sums = groupSums(in);
    if (sums.empty()) {
        throw std::runtime_error("day 1: empty input");
    }
    const std::size_t top = std::min<std::size_t>(3, sums.size());
    std::partial_sort(sums.begin(), sums.begin() + static_cast<std::ptrdiff_t>(top), sums.end(), std::greater<>());
    long long total = 0;
    for (std::size_t i = 0; i < top; ++i) {
        total += sums[i];
    }
    return total;
}

}  // namespace aoc::day01
