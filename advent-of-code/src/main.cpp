// aoc <day> <input-file>      (use "-" to read the puzzle input from standard input)
//
// Prints the answers for both parts of the given Advent of Code 2022 day. Puzzle inputs are personal to each
// account and are deliberately not part of this repository: download yours and pass its path.
#include <fstream>
#include <iostream>
#include <sstream>
#include <stdexcept>
#include <string>

#include "days.hpp"

namespace {

/// Whole puzzle input as text; "-" means standard input.
std::string readInput(const std::string& path) {
    std::ostringstream text;
    if (path == "-") {
        text << std::cin.rdbuf();
    } else {
        std::ifstream file(path, std::ios::binary);
        if (!file) {
            throw std::runtime_error("cannot open input file '" + path + "'");
        }
        text << file.rdbuf();
    }
    return text.str();
}

long long solve(long long (*part)(std::istream&), const std::string& input) {
    std::istringstream stream(input);
    return part(stream);
}

}  // namespace

int main(int argc, char** argv) {
    if (argc != 3) {
        std::cerr << "usage: " << argv[0] << " <day: 1|2|3|6> <input-file | ->\n";
        return 2;
    }
    try {
        int number = 0;
        try {
            std::size_t used = 0;
            number = std::stoi(argv[1], &used);
            if (used != std::string(argv[1]).size()) {
                throw std::invalid_argument("trailing characters");
            }
        } catch (const std::logic_error&) {  // std::invalid_argument or std::out_of_range
            std::cerr << "invalid day '" << argv[1] << "'\n"
                      << "usage: " << argv[0] << " <day: 1|2|3|6> <input-file | ->\n";
            return 2;
        }
        const aoc::Day* day = aoc::findDay(number);
        if (day == nullptr) {
            std::cerr << "day " << number << " is not implemented (available: 1, 2, 3, 6)\n";
            return 2;
        }
        const std::string input = readInput(argv[2]);
        std::cout << "Day " << number << " part 1: " << solve(day->part1, input) << '\n';
        std::cout << "Day " << number << " part 2: " << solve(day->part2, input) << '\n';
    } catch (const std::exception& e) {
        std::cerr << "error: " << e.what() << '\n';
        return 1;
    }
    return 0;
}
