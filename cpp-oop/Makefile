# C++ OOP demo: Canvas / Figure class hierarchy with virtual drawing and file output.
CXX      ?= g++
CXXFLAGS ?= -O2
CXXFLAGS += -std=c++17 -Wall -Wextra -Wpedantic -Iinclude
BUILD    := build

LIB_SRC  := src/canvas.cpp src/figures.cpp src/scene.cpp
LIB_OBJ  := $(LIB_SRC:src/%.cpp=$(BUILD)/%.o)
HEADERS  := $(wildcard include/*.hpp)

.PHONY: all test run clean

all: $(BUILD)/canvas_demo

$(BUILD):
	mkdir -p $(BUILD)

$(BUILD)/%.o: src/%.cpp $(HEADERS) | $(BUILD)
	$(CXX) $(CXXFLAGS) -c $< -o $@

$(BUILD)/canvas_demo: $(BUILD)/main.o $(LIB_OBJ)
	$(CXX) $(CXXFLAGS) $^ -o $@

$(BUILD)/run_tests: tests/test_main.cpp $(LIB_OBJ) $(HEADERS) | $(BUILD)
	$(CXX) $(CXXFLAGS) tests/test_main.cpp $(LIB_OBJ) -o $@

test: $(BUILD)/run_tests
	./$(BUILD)/run_tests

run: $(BUILD)/canvas_demo
	./$(BUILD)/canvas_demo examples/scene.txt

clean:
	rm -rf $(BUILD)
