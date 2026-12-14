# uj-coursework

![CI](https://github.com/JPalgo/uj-coursework/actions/workflows/ci.yml/badge.svg)

Some of my assignments from Applied Computer Science at the Jagiellonian University. The originals were loose files
built against interfaces from the instructors, so I redefined those interfaces, fixed the bugs I found and added
tests to each part. I also added a few things that were not in the submitted versions: the scene file parser and
`Circle` in the C++ part, parentheses, `REM`, `<=`/`>=`/`<>` and a step limit in the BASIC interpreter, and the
launcher in the C part.

## What's here

- `java/` - OOP and concurrency assignments (Gradle, JUnit 5): a small BASIC interpreter, an accumulator calculator,
  closest pair of points with a thread pool, a minimum-distance point set, a substitution cipher breaker, dice
  experiments and neighbour counts on a torus grid.
- `c-systems/` - operating systems: producer and consumer processes that copy a file through a named pipe (FIFO),
  plus a launcher that starts both with `fork`/`exec`. Linux or WSL only.
- `cpp-oop/` - C++ OOP: an abstract `Canvas` and a `Figure` hierarchy drawn as ASCII art, with a small scene file format.
- `advent-of-code/` - Advent of Code 2022 in C++17, days 1, 2, 3 and 6.

Each folder has its own short README.

## Build and test

Java needs JDK 17, the rest only needs a compiler and `make`.

```bash
cd java && ./gradlew test        # 68 tests, gradlew.bat on Windows
cd java && ./gradlew run         # demo: BASIC program + closest pair

make -C cpp-oop test run         # 15 tests, then draws examples/scene.txt
make -C advent-of-code test samples
make -C advent-of-code run DAY=1 INPUT=inputs/day01.txt   # your own input, inputs/ is git-ignored
make -C c-systems test           # unit test + end-to-end script
```

CI runs the Gradle build and `make test` for the three native parts with gcc and clang on Ubuntu.

## Notes

- The closest pair search is still O(n^2), because the distance function can be anything (not necessarily a metric),
  so divide and conquer does not apply. Threads get rows of the comparison triangle round-robin, since row i has
  n-i-1 comparisons and contiguous blocks would leave the last thread almost idle.
- Pairs are stored as list indices and ties go to the smallest `(first, second)`, so the parallel result is exactly
  the same as brute force. The tests check that on random, tied and duplicated points with 1 to 1000 threads.
- The original interpreter swallowed exceptions with `printStackTrace()`. Now a bad line throws `BasicException`
  with the line number, and arithmetic uses `Math.*Exact`.
- The dice estimator only checks the clock between trials, so an interrupted trial is not counted as a miss.
  The clock can be injected in tests.
- The C and C++ tests use a tiny self-registering runner instead of a test framework, so `make` is enough.
- AoC puzzle inputs are not in the repo (they are per account). `samples/` has small inputs I wrote myself.

## TODO

- parse each BASIC line once instead of on every execution
- more Advent of Code days
- benchmark the parallel closest pair for different thread counts

MIT license.
