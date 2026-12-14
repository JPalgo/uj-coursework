// Dependency-free tests. All inputs are small hand-made examples whose answers were worked out by hand
// (or by an independent, deliberately naive reference implementation below), not real puzzle inputs.
#include <functional>
#include <iostream>
#include <random>
#include <set>
#include <sstream>
#include <stdexcept>
#include <string>
#include <vector>

#include "days.hpp"

namespace {

struct TestCase {
    std::string name;
    std::function<void()> body;
};

std::vector<TestCase>& registry() {
    static std::vector<TestCase> tests;
    return tests;
}

struct Registrar {
    Registrar(const char* name, std::function<void()> body) { registry().push_back({name, std::move(body)}); }
};

#define TEST(name)                                  \
    static void name();                             \
    static Registrar registrar_##name(#name, name); \
    static void name()

#define CHECK_EQ(actual, expected)                                                                  \
    do {                                                                                            \
        const auto a_ = (actual);                                                                   \
        const auto e_ = (expected);                                                                 \
        if (!(a_ == e_)) {                                                                          \
            std::ostringstream os_;                                                                 \
            os_ << __FILE__ << ":" << __LINE__ << ": " #actual " = " << a_ << ", expected " << e_;  \
            throw std::runtime_error(os_.str());                                                    \
        }                                                                                           \
    } while (0)

#define CHECK_THROWS(statement)                  \
    do {                                         \
        bool thrown_ = false;                    \
        try {                                    \
            statement;                           \
        } catch (const std::runtime_error&) {    \
            thrown_ = true;                      \
        }                                        \
        if (!thrown_) {                          \
            throw std::runtime_error(std::string(__FILE__) + ":" + std::to_string(__LINE__) + ": expected an exception from " #statement); \
        }                                        \
    } while (0)

using Part = long long (*)(std::istream&);

long long run(Part part, const std::string& text) {
    std::istringstream in(text);
    return part(in);
}

// ---------------------------------------------------------------------------------------------- day 1

TEST(day01_groups) {
    const std::string input = "10\n20\n\n5\n\n7\n8\n9\n";  // sums: 30, 5, 24
    CHECK_EQ(run(aoc::day01::part1, input), 30LL);
    CHECK_EQ(run(aoc::day01::part2, input), 59LL);
}

TEST(day01_formatting_variants) {
    CHECK_EQ(run(aoc::day01::part1, "1\n2\n\n4"), 4LL);                  // no trailing newline
    CHECK_EQ(run(aoc::day01::part1, "1\r\n2\r\n\r\n2\r\n"), 3LL);         // CRLF line endings
    CHECK_EQ(run(aoc::day01::part1, "\n\n7\n\n\n\n3\n\n\n"), 7LL);       // repeated blank lines
}

TEST(day01_fewer_than_three_groups) {
    CHECK_EQ(run(aoc::day01::part2, "4\n\n6\n"), 10LL);
    CHECK_EQ(run(aoc::day01::part2, "4\n"), 4LL);
}

TEST(day01_large_values_do_not_overflow_int) {
    CHECK_EQ(run(aoc::day01::part1, "2000000000\n2000000000\n"), 4000000000LL);
}

TEST(day01_errors) {
    CHECK_THROWS(run(aoc::day01::part1, ""));
    CHECK_THROWS(run(aoc::day01::part1, "12\nabc\n"));
    CHECK_THROWS(run(aoc::day01::part2, "12x\n"));
}

// ---------------------------------------------------------------------------------------------- day 2

// Explicit 3x3 tables, independent of the modular arithmetic used by the solution.
int tableScore(char opponent, char second, bool secondIsOutcome) {
    const std::string shapes = "ABC";  // rock, paper, scissors; each beats the previous one
    const int opp = static_cast<int>(shapes.find(opponent));
    int mine;
    int outcome;  // 0 loss, 1 draw, 2 win
    if (!secondIsOutcome) {
        mine = second - 'X';
        outcome = mine == opp ? 1 : (mine == (opp + 1) % 3 ? 2 : 0);
    } else {
        outcome = second - 'X';
        mine = outcome == 1 ? opp : (outcome == 2 ? (opp + 1) % 3 : (opp + 2) % 3);
    }
    return mine + 1 + 3 * outcome;
}

TEST(day02_hand_computed) {
    // part 1 scores: A Z = 3 (loss), B Y = 5 (draw), C X = 7 (win), A X = 4 (draw)
    // part 2 scores: A Z = 8,        B Y = 5,        C X = 2,       A X = 3
    const std::string input = "A Z\nB Y\nC X\nA X\n";
    CHECK_EQ(run(aoc::day02::part1, input), 19LL);
    CHECK_EQ(run(aoc::day02::part2, input), 18LL);
}

TEST(day02_all_nine_combinations_match_the_tables) {
    for (char o : std::string("ABC")) {
        for (char s : std::string("XYZ")) {
            const std::string line = std::string(1, o) + " " + s + "\n";
            CHECK_EQ(run(aoc::day02::part1, line), static_cast<long long>(tableScore(o, s, false)));
            CHECK_EQ(run(aoc::day02::part2, line), static_cast<long long>(tableScore(o, s, true)));
        }
    }
}

TEST(day02_errors) {
    CHECK_THROWS(run(aoc::day02::part1, "A\n"));
    CHECK_THROWS(run(aoc::day02::part1, "D X\n"));
    CHECK_THROWS(run(aoc::day02::part2, "A W\n"));
    CHECK_EQ(run(aoc::day02::part1, ""), 0LL);
}

// ---------------------------------------------------------------------------------------------- day 3

TEST(day03_part1_hand_computed) {
    // aAb|BaC -> a (1);  pQr|Spt -> p (16);  zZa|AZb -> Z (52)
    CHECK_EQ(run(aoc::day03::part1, "aAbBaC\npQrSpt\nzZaAZb\n"), 69LL);
}

TEST(day03_part2_hand_computed) {
    // group 1 shares only 'b' (2); group 2 shares only 'P' (42)
    const std::string input = "abcXY\ndbeYZ\nfbgXQ\nmnoPq\nxPyzm\nwvuPk\n";
    CHECK_EQ(run(aoc::day03::part2, input), 44LL);
}

TEST(day03_errors) {
    CHECK_THROWS(run(aoc::day03::part1, "abc\n"));      // odd length
    CHECK_THROWS(run(aoc::day03::part1, "abcd\n"));     // no common item
    CHECK_THROWS(run(aoc::day03::part1, "aabb\n"));     // no common item between halves
    CHECK_THROWS(run(aoc::day03::part1, "abab\n"));     // two common item types
    CHECK_THROWS(run(aoc::day03::part1, "a1\n"));       // invalid character
    CHECK_THROWS(run(aoc::day03::part2, "a\na\n"));     // not a multiple of three
}

// ---------------------------------------------------------------------------------------------- day 6

long long naiveMarkerEnd(const std::string& s, std::size_t n) {
    for (std::size_t end = n; end <= s.size(); ++end) {
        std::set<char> window(s.begin() + static_cast<std::ptrdiff_t>(end - n), s.begin() + static_cast<std::ptrdiff_t>(end));
        if (window.size() == n) {
            return static_cast<long long>(end);
        }
    }
    return -1;
}

TEST(day06_hand_computed) {
    CHECK_EQ(run(aoc::day06::part1, "abcdxyzw\n"), 4LL);
    CHECK_EQ(run(aoc::day06::part1, "aabcdd\n"), 5LL);           // aabc, abcd -> ends at 5
    CHECK_EQ(run(aoc::day06::part2, "abcdefghijklmnabc\n"), 14LL);
    CHECK_EQ(run(aoc::day06::part2, "zzabcdefghijklmnoz"), 15LL);  // z a b ... m (indices 1..14) is the first window
}

TEST(day06_window_must_be_pairwise_distinct) {
    CHECK_EQ(run(aoc::day06::part1, "abcabcdef"), 7LL);  // abca, bcab, cabc repeat a letter; abcd (indices 3..6) does not
    CHECK_EQ(aoc::day06::markerEnd("abcabcdef", 4), naiveMarkerEnd("abcabcdef", 4));
}

TEST(day06_matches_naive_reference_on_random_signals) {
    std::mt19937 rng(2022);
    for (int round = 0; round < 500; ++round) {
        const int alphabet = 4 + static_cast<int>(rng() % 20);
        std::string signal;
        for (int i = 0; i < 200; ++i) {
            signal.push_back(static_cast<char>('a' + static_cast<int>(rng() % static_cast<unsigned>(alphabet))));
        }
        for (std::size_t n : {1u, 2u, 4u, 14u}) {
            const long long expected = naiveMarkerEnd(signal, n);
            if (expected < 0) {
                CHECK_THROWS(aoc::day06::markerEnd(signal, n));
            } else {
                CHECK_EQ(aoc::day06::markerEnd(signal, n), expected);
            }
        }
    }
}

TEST(day06_errors) {
    CHECK_THROWS(run(aoc::day06::part1, ""));
    CHECK_THROWS(run(aoc::day06::part1, "aaaa\n"));
    CHECK_THROWS(run(aoc::day06::part2, "abcd\n"));
}

// ---------------------------------------------------------------------------------------------- registry

TEST(registry_knows_the_implemented_days) {
    for (int day : {1, 2, 3, 6}) {
        CHECK_EQ(aoc::findDay(day) != nullptr, true);
    }
    CHECK_EQ(aoc::findDay(4) == nullptr, true);
}

}  // namespace

int main() {
    int failed = 0;
    for (const TestCase& test : registry()) {
        try {
            test.body();
            std::cout << "[ ok ] " << test.name << '\n';
        } catch (const std::exception& e) {
            ++failed;
            std::cout << "[FAIL] " << test.name << "\n  " << e.what() << '\n';
        }
    }
    std::cout << (registry().size() - static_cast<std::size_t>(failed)) << "/" << registry().size() << " tests passed\n";
    return failed == 0 ? 0 : 1;
}
