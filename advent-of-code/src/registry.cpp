#include "days.hpp"

namespace aoc {

const Day* findDay(int number) {
    static const Day days[] = {
        {1, day01::part1, day01::part2},
        {2, day02::part1, day02::part2},
        {3, day03::part1, day03::part2},
        {6, day06::part1, day06::part2},
    };
    for (const Day& day : days) {
        if (day.number == number) {
            return &day;
        }
    }
    return nullptr;
}

}  // namespace aoc
