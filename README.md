<p align="center"><img src="docs/banner.svg" alt="uj-coursework: Java, C and C++ coursework" width="100%"></p>

# uj-coursework

**Selected university coursework (Java, C, C++) rewritten as small, tested, CI-built projects.**

![CI](https://github.com/JPalgo/uj-coursework/actions/workflows/ci.yml/badge.svg)
![License: MIT](https://img.shields.io/badge/license-MIT-4FD8EB)
![Java 17](https://img.shields.io/badge/Java-17-E9A23B)
![C11](https://img.shields.io/badge/C-gnu11-4FD8EB)
![C++17](https://img.shields.io/badge/C%2B%2B-17-E9A23B)

## Overview

These are assignments from my Applied Computer Science studies at the Jagiellonian University. The originals were
submitted as loose files built against instructor-provided interfaces. Here each one is **rewritten and extended**
into a self-contained project: the interfaces are re-defined, bugs I found are fixed, and every part has automated
tests and a CI job. New compared with the submitted versions: the scene-file parser and `Circle` (C++), parenthesised
expressions, `REM`, `<=`/`>=`/`<>` and the step limit in the interpreter (Java), and the `mkdtemp`-based launcher with
failure supervision (C).

| Folder | Language | Course area | What it demonstrates |
|---|---|---|---|
| [`java/`](java) | Java 17, Gradle, JUnit 5 | Object-oriented programming, concurrency | A line-numbered BASIC interpreter with an expression parser; an accumulator-machine calculator; a **parallel closest-pair search** (`ExecutorService`/`Callable`/`Future`) verified against a brute-force reference; a minimum-distance point set; a known-plaintext substitution-cipher breaker; asynchronous dice experiments; torus-grid neighbour statistics |
| [`c-systems/`](c-systems) | C (gnu11), POSIX, Make | Operating systems | **Producer/consumer over a named pipe (FIFO)** as two separate processes, a launcher using `fork`/`exec`/`waitpid`, byte-exact I/O loops, failure handling that cannot deadlock |
| [`cpp-oop/`](cpp-oop) | C++17, Make | Object-oriented programming in C++ | An abstract `Canvas` and a `Figure` hierarchy with **virtual dispatch**, RAII/`unique_ptr` ownership, a small scene-file parser, ASCII file output, golden-output tests |
| [`advent-of-code/`](advent-of-code) | C++17, Make | Programming practice | Advent of Code 2022, days 1, 2, 3 and 6, as pure functions over `std::istream` with tests on hand-made inputs |

## Architecture

```mermaid
flowchart LR
    subgraph J["java/"]
        BI["BasicInterpreter"] --> EE["ExpressionEvaluator"]
        EL["Eliminator"] --> CP["ClosestPair (bruteForce, parallel)"]
        MS["MinDistanceSet"]
        CD["CribDecrypter"]
        DL["DiceLab"] --- PE["ProbabilityEstimator"]
        TS["TorusStatistics"]
    end
    subgraph C["c-systems/"]
        L["launcher"] -->|"fork + exec"| P["producer"]
        L -->|"fork + exec"| K["consumer"]
        P -->|"named pipe (FIFO)"| K
    end
    subgraph X["cpp-oop/"]
        SC["Scene parser"] --> F["Figure: Rectangle, Square, Triangle, Circle"]
        F -->|"draw(Canvas&)"| CV["Canvas"]
        CV --> AC["AsciiCanvas"] --> OUT[("text file")]
    end
    subgraph A["advent-of-code/"]
        M["aoc main"] --> D["day01, day02, day03, day06"]
    end
```

## Features

- **Java:** interpreter with `LET / PRINT / INPUT / IF / GOTO / GOSUB / RETURN / END`, precedence-aware expressions, exact arithmetic, line-numbered errors and a step limit against runaway loops.
- **Java:** closest-pair search that is deterministic on ties, so the parallel result is *identical* to the sequential one.
- **C:** data of any size and content (including NUL bytes) travels through the FIFO unchanged; the launcher cleans up its temporary FIFO even when a child fails (it terminates the surviving process instead of leaving it blocked).
- **C++:** figures only know the abstract `Canvas`, so new output media need no change to any figure (a test double proves it).
- **AoC:** answers are computed from a file path argument; puzzle inputs are never stored in the repository.

## Tech stack

Java 17 · Gradle (wrapper) · JUnit 5 · C (gnu11, POSIX) · C++17 · GNU Make · GitHub Actions (gcc and clang on Ubuntu).

## Getting started

Everything builds with a plain compiler and `make`; Java needs a JDK 17 and uses the included Gradle wrapper.

```bash
# Java (from the repository root)
(cd java && ./gradlew test)               # Windows: gradlew.bat test
(cd java && ./gradlew run)                # small demo: interpreter + closest pair

# C++ canvas demo
make -C cpp-oop test run

# Advent of Code
make -C advent-of-code test samples
make -C advent-of-code run DAY=1 INPUT=inputs/day01.txt   # your own puzzle input; inputs/ is git-ignored

# C / POSIX (Linux or macOS)
make -C c-systems test
```

## Testing

| Part | Command | Tests |
|---|---|---|
| `java/` | `./gradlew test` | 65 JUnit 5 tests, including parallel-vs-brute-force on random, tied and duplicated points with 1 to 1000 threads |
| `cpp-oop/` | `make test` | 15 tests: golden pictures for each figure, clipping, parser errors, file output, polymorphism through a test double |
| `advent-of-code/` | `make test` | 16 tests: hand-computed answers, all 9 rock-paper-scissors combinations against an independent table, 500 random signals against a naive reference |
| `c-systems/` | `make test` | unit test for the chunked copy loop (empty, boundary and 1 MiB sizes) plus an end-to-end script: launcher, hand-made FIFO, failure and clean-up paths |

CI (`.github/workflows/ci.yml`) runs the Java build and, for the three native projects, every `make test` with both gcc and clang.

## Project structure

```
uj-coursework/
├── java/              Gradle project (src/main, src/test, wrapper)
├── c-systems/         src/ (producer, consumer, launcher, ipc_io), tests/, Makefile
├── cpp-oop/           include/, src/, tests/, examples/scene.txt, Makefile
├── advent-of-code/    src/ (one file per day), tests/, samples/, Makefile
├── docs/banner.svg
└── .github/workflows/ci.yml
```

## Design decisions & trade-offs

- **Closest pair stays O(n²).** The distance function is pluggable and need not be a metric, which rules out the O(n log n) divide-and-conquer algorithm. Parallelism only improves the constant factor. Rows of the comparison triangle are dealt out round-robin because row *i* costs *n−i−1* comparisons; contiguous blocks would leave the last thread nearly idle.
- **Index-based pairs.** A pair is identified by list positions, not `equals`, so duplicate points are handled and ties break by smallest `(first, second)`. That is what makes "parallel equals brute force" a testable property instead of "usually".
- **The interpreter fails loudly.** The original swallowed exceptions with `printStackTrace()`. Now a bad line raises `BasicException` with the line number; arithmetic uses `Math.*Exact`.
- **Estimates are not biased by the clock.** The time-boxed dice estimator only checks the clock between trials; abandoning a half-finished trial and counting it as a miss would skew every probability downwards. The clock is injectable, so tests are deterministic.
- **FIFO with explicit EOF.** The producer closing the pipe *is* the end-of-file signal; no length header or sentinel is needed. The original wrote a full 1024-byte buffer per line regardless of how much was read.
- **No test framework dependencies in C/C++.** A tiny self-registering runner keeps the native projects buildable with just `make` and a compiler.

## What I'd improve next

- Replace the hand-rolled parser in `cpp-oop` with a proper grammar and add `Canvas` back ends for images.
- Give the BASIC interpreter a compile-to-AST step instead of re-parsing each executed line.
- Add property-based tests (jqwik) for the interpreter and the point set.
- Add the remaining Advent of Code days and a benchmark for the parallel closest pair across thread counts.

## License

MIT, see [LICENSE](LICENSE). © 2026 Jakub Pawlikowski.
