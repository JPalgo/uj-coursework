#include <istream>
#include <stdexcept>
#include <string>

#include "days.hpp"

namespace aoc::day02 {

namespace {

// Shapes are numbered 0 = rock, 1 = paper, 2 = scissors; each shape beats the one before it (mod 3).
// Outcomes are numbered 0 = loss, 1 = draw, 2 = win and are worth 3 * outcome points.

struct Round {
    int opponent;  // 0..2 from A..C
    int mine;      // 0..2 from X..Z
};

template <typename Scorer>
long long total(std::istream& in, Scorer scorer) {
    long long sum = 0;
    std::string line;
    while (std::getline(in, line)) {
        if (!line.empty() && line.back() == '\r') {
            line.pop_back();
        }
        if (line.empty()) {
            continue;
        }
        if (line.size() != 3 || line[0] < 'A' || line[0] > 'C' || line[1] != ' ' || line[2] < 'X' || line[2] > 'Z') {
            throw std::runtime_error("day 2: malformed round '" + line + "'");
        }
        sum += scorer(Round{line[0] - 'A', line[2] - 'X'});
    }
    return sum;
}

}  // namespace

long long part1(std::istream& in) {
    return total(in, [](Round r) {
        const int outcome = (r.mine - r.opponent + 1 + 3) % 3;  // my shape relative to theirs
        return (r.mine + 1) + 3 * outcome;
    });
}

long long part2(std::istream& in) {
    return total(in, [](Round r) {
        const int outcome = r.mine;                             // second column is the wanted result
        const int shape = (r.opponent + outcome - 1 + 3) % 3;   // loss: one before, draw: same, win: one after
        return (shape + 1) + 3 * outcome;
    });
}

}  // namespace aoc::day02
