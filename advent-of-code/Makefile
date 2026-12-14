# Advent of Code 2022 solutions (C++17). `make test` runs the tests, `make run DAY=1 INPUT=inputs/day01.txt` solves a day.
CXX      ?= g++
CXXFLAGS ?= -O2
CXXFLAGS += -std=c++17 -Wall -Wextra -Wpedantic -Isrc
BUILD    := build

SOLUTIONS := $(BUILD)/registry.o $(BUILD)/day01.o $(BUILD)/day02.o $(BUILD)/day03.o $(BUILD)/day06.o

.PHONY: all test run samples clean

all: $(BUILD)/aoc

$(BUILD):
	mkdir -p $(BUILD)

$(BUILD)/%.o: src/%.cpp src/days.hpp | $(BUILD)
	$(CXX) $(CXXFLAGS) -c $< -o $@

$(BUILD)/aoc: $(BUILD)/main.o $(SOLUTIONS)
	$(CXX) $(CXXFLAGS) $^ -o $@

$(BUILD)/run_tests: tests/test_days.cpp $(SOLUTIONS) src/days.hpp | $(BUILD)
	$(CXX) $(CXXFLAGS) tests/test_days.cpp $(SOLUTIONS) -o $@

test: $(BUILD)/run_tests
	./$(BUILD)/run_tests

# Usage: make run DAY=1 INPUT=inputs/day01.txt   (inputs/ is git-ignored)
run: $(BUILD)/aoc
	./$(BUILD)/aoc $(DAY) $(INPUT)

# Runs every day on the small hand-made files in samples/.
samples: $(BUILD)/aoc
	./$(BUILD)/aoc 1 samples/day01.txt
	./$(BUILD)/aoc 2 samples/day02.txt
	./$(BUILD)/aoc 3 samples/day03.txt
	./$(BUILD)/aoc 6 samples/day06.txt

clean:
	rm -rf $(BUILD)
