# java: library of small course projects

JDK 17, Gradle wrapper, JUnit 5 (65 tests). See the [top-level README](../README.md) for the overview.

```bash
./gradlew test     # Windows: gradlew.bat test
./gradlew run      # demo: BASIC program + parallel closest pair
```

| Package | Contents |
|---|---|
| `coursework.calculator` | `AccumulatorCalculator` (accumulator, memory, bounded stack); `BasicInterpreter` + `ExpressionEvaluator` for a line-numbered BASIC dialect |
| `coursework.geometry` | `ClosestPair` (`bruteForce` and `parallel` with `ExecutorService`/`Callable`/`Future`), `Eliminator` (drops the closest pair from a point stream) |
| `coursework.points` | `MinDistanceSet`: points that must stay a minimum distance apart under a pluggable measure |
| `coursework.crypto` | `CribDecrypter`: recovers a substitution-cipher key from a known phrase |
| `coursework.dice` | `DiceLab` (background roll experiments) and `ProbabilityEstimator` (time-boxed Monte Carlo) |
| `coursework.grid` | `TorusStatistics`: neighbour counts on a wrap-around grid |

BASIC example:

```
10 LET n = 5
20 LET total = 0
30 LET total = total + n * n
40 LET n = n - 1
50 IF n > 0 THEN 30
60 PRINT total        -> 55
```
