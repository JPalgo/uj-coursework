#pragma once

#include <functional>
#include <iosfwd>
#include <string>

/// Advent of Code 2022 solutions (days 1, 2, 3 and 6).
///
/// Every part is a pure function from the puzzle text (any std::istream) to the numeric answer, which keeps
/// the solutions testable without touching the file system. Malformed input raises std::runtime_error.
namespace aoc {

struct Day {
    int number;
    long long (*part1)(std::istream&);
    long long (*part2)(std::istream&);
};

namespace day01 {  // Calorie counting
long long part1(std::istream& in);  // largest per-group sum
long long part2(std::istream& in);  // sum of the three largest group sums
}  // namespace day01

namespace day02 {  // Rock paper scissors
long long part1(std::istream& in);  // second column = my shape
long long part2(std::istream& in);  // second column = desired outcome
}  // namespace day02

namespace day03 {  // Rucksack reorganisation
long long part1(std::istream& in);  // item shared by both halves of each line
long long part2(std::istream& in);  // item shared by each group of three lines
}  // namespace day03

namespace day06 {  // Tuning trouble
long long part1(std::istream& in);  // end of the first window of 4 distinct characters
long long part2(std::istream& in);  // ... of 14 distinct characters
/// Index (1-based) of the last character of the first window of `length` pairwise-different characters.
long long markerEnd(const std::string& signal, std::size_t length);
}  // namespace day06

/// Registry used by the command-line driver.
const Day* findDay(int number);

}  // namespace aoc
