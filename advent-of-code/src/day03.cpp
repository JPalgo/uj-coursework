#include <bitset>
#include <istream>
#include <stdexcept>
#include <string>
#include <vector>

#include "days.hpp"

namespace aoc::day03 {

namespace {

using ItemSet = std::bitset<53>;  // bit 1..52 = priority of the item type

int priority(char item) {
    if (item >= 'a' && item <= 'z') {
        return item - 'a' + 1;
    }
    if (item >= 'A' && item <= 'Z') {
        return item - 'A' + 27;
    }
    throw std::runtime_error(std::string("day 3: invalid item '") + item + "'");
}

ItemSet itemsOf(const std::string& text) {
    ItemSet set;
    for (char c : text) {
        set.set(static_cast<std::size_t>(priority(c)));
    }
    return set;
}

/// Priority of the single item type present in `set`.
int onlyItem(const ItemSet& set, const std::string& context) {
    if (set.count() != 1) {
        throw std::runtime_error("day 3: expected exactly one common item type in " + context);
    }
    for (std::size_t p = 1; p < set.size(); ++p) {
        if (set.test(p)) {
            return static_cast<int>(p);
        }
    }
    return 0;  // unreachable: count() == 1
}

std::vector<std::string> readLines(std::istream& in) {
    std::vector<std::string> lines;
    std::string line;
    while (std::getline(in, line)) {
        if (!line.empty() && line.back() == '\r') {
            line.pop_back();
        }
        if (!line.empty()) {
            lines.push_back(line);
        }
    }
    return lines;
}

}  // namespace

long long part1(std::istream& in) {
    long long sum = 0;
    for (const std::string& line : readLines(in)) {
        if (line.size() % 2 != 0) {
            throw std::runtime_error("day 3: odd-length rucksack '" + line + "'");
        }
        const std::size_t half = line.size() / 2;
        sum += onlyItem(itemsOf(line.substr(0, half)) & itemsOf(line.substr(half)), "'" + line + "'");
    }
    return sum;
}

long long part2(std::istream& in) {
    const std::vector<std::string> lines = readLines(in);
    if (lines.size() % 3 != 0) {
        throw std::runtime_error("day 3: number of rucksacks is not a multiple of 3");
    }
    long long sum = 0;
    for (std::size_t i = 0; i < lines.size(); i += 3) {
        sum += onlyItem(itemsOf(lines[i]) & itemsOf(lines[i + 1]) & itemsOf(lines[i + 2]),
                        "group starting at line " + std::to_string(i + 1));
    }
    return sum;
}

}  // namespace aoc::day03
