# advent-of-code: C++17

Solutions to [Advent of Code](https://adventofcode.com) 2022, days 1 (calorie counting), 2 (rock paper scissors),
3 (rucksacks) and 6 (tuning trouble).

```bash
make test                                   # 16 tests on hand-made inputs
make samples                                # all days on the tiny files in samples/
make run DAY=3 INPUT=inputs/day03.txt       # your own puzzle input
./build/aoc 6 -                             # "-" reads the input from standard input
```

- Each part is a pure function `long long part(std::istream&)`, so tests feed it strings and no files are needed.
- Malformed input raises `std::runtime_error` with a message instead of silently producing a wrong number.
- Puzzle inputs are specific to each AoC account and are **not** included. Put yours in `inputs/` (git-ignored).
- The inputs in `samples/` and `tests/` are small examples I wrote myself; their answers were worked out by hand.
- Day 6 uses an O(n) sliding window with per-character counters instead of re-scanning the window.
