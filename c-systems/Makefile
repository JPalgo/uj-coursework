# Producer/consumer over a named pipe (POSIX). Build on Linux (or WSL): `make`, test: `make test`.
CC      ?= cc
CFLAGS  ?= -O2
CFLAGS  += -std=gnu11 -Wall -Wextra -Wpedantic
BUILD   := build

PROGRAMS := $(BUILD)/producer $(BUILD)/consumer $(BUILD)/launcher
IO_OBJ   := $(BUILD)/ipc_io.o

.PHONY: all test unit e2e clean

all: $(PROGRAMS)

$(BUILD):
	mkdir -p $(BUILD)

$(BUILD)/%.o: src/%.c src/ipc_io.h | $(BUILD)
	$(CC) $(CFLAGS) -c $< -o $@

$(BUILD)/producer: src/producer.c $(IO_OBJ) | $(BUILD)
	$(CC) $(CFLAGS) $< $(IO_OBJ) -o $@

$(BUILD)/consumer: src/consumer.c $(IO_OBJ) | $(BUILD)
	$(CC) $(CFLAGS) $< $(IO_OBJ) -o $@

$(BUILD)/launcher: src/launcher.c | $(BUILD)
	$(CC) $(CFLAGS) $< -o $@

$(BUILD)/test_ipc_io: tests/test_ipc_io.c $(IO_OBJ) | $(BUILD)
	$(CC) $(CFLAGS) $< $(IO_OBJ) -o $@

unit: $(BUILD)/test_ipc_io
	cd $(BUILD) && ./test_ipc_io

e2e: all
	bash tests/e2e.sh $(BUILD)

test: unit e2e

clean:
	rm -rf $(BUILD)
