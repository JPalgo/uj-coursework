#!/usr/bin/env bash
# End-to-end tests for the FIFO producer/consumer pair.
# usage: tests/e2e.sh <build-dir>
set -euo pipefail

BUILD="$(cd "${1:?usage: e2e.sh <build-dir>}" && pwd)"
WORK="$(mktemp -d)"
trap 'rm -rf "$WORK"' EXIT

fail() { echo "FAIL: $*" >&2; exit 1; }

# --- test data: empty, tiny text, odd binary size with NULs, 1 MiB+ (larger than a pipe buffer) -----------------
: > "$WORK/empty.bin"
printf 'hello, fifo\n' > "$WORK/small.txt"
head -c 100003 /dev/urandom > "$WORK/odd.bin"
head -c 1048589 /dev/urandom > "$WORK/large.bin"
{ head -c 5000 /dev/zero; printf 'tail'; } > "$WORK/zeros.bin"

# --- 1. launcher: fork + exec both processes ------------------------------------------------------------------
for name in empty.bin small.txt odd.bin large.bin zeros.bin; do
    timeout 20 "$BUILD/launcher" "$WORK/$name" "$WORK/out-$name" > /dev/null \
        || fail "launcher failed for $name"
    cmp "$WORK/$name" "$WORK/out-$name" || fail "output differs for $name"
    echo "ok   launcher  $name ($(stat -c %s "$WORK/$name") bytes)"
done

# --- 2. unrelated processes talking through a FIFO created by hand --------------------------------------------
mkfifo "$WORK/manual.fifo"
timeout 20 "$BUILD/consumer" "$WORK/manual.fifo" "$WORK/out-manual" > /dev/null &
consumer_pid=$!
timeout 20 "$BUILD/producer" "$WORK/manual.fifo" "$WORK/large.bin" > /dev/null
wait "$consumer_pid"
cmp "$WORK/large.bin" "$WORK/out-manual" || fail "manual FIFO output differs"
echo "ok   manual FIFO"

# --- 3. failure handling: a missing input must fail fast, not hang, and leave no FIFO behind --------------------
mkdir "$WORK/tmp"
if TMPDIR="$WORK/tmp" timeout 20 "$BUILD/launcher" "$WORK/does-not-exist" "$WORK/out-missing" 2> /dev/null; then
    fail "launcher should fail when the input file is missing"
fi
[ -z "$(ls -A "$WORK/tmp")" ] || fail "launcher left temporary files behind"
echo "ok   missing input fails fast and cleans up"

# --- 4. usage errors --------------------------------------------------------------------------------------------
if "$BUILD/producer" 2> /dev/null; then fail "producer without arguments should fail"; fi
if "$BUILD/consumer" 2> /dev/null; then fail "consumer without arguments should fail"; fi
echo "ok   usage errors"

echo "all end-to-end tests passed"
