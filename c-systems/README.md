# c-systems

Operating systems assignment: two separate processes copy a file through a named pipe (FIFO). POSIX only, so it
needs Linux or WSL.

A FIFO is a pipe with a name in the file system, so unlike `pipe()` the two ends don't have to be related processes.

What the launcher does:

1. `mkdtemp()` + `mkfifo()` to create the pipe in a temporary directory
2. fork + exec `producer <fifo> <input>` and `consumer <fifo> <output>`
3. both block in `open()` on the FIFO until the other end is opened, so no extra handshake is needed
4. the producer copies the input into the pipe in chunks and closes it; the consumer gets `read() == 0` as EOF
5. waits for both children, then removes the FIFO and the directory

Notes:

- No length prefix or sentinel, closing the pipe is the end of data, so binary files work too.
- `copy_fd()` writes only the bytes `read()` returned and `write_all()` retries short writes and `EINTR`. My first
  version wrote a fixed 1024-byte buffer for every line and printed it with `fputs`, which broke anything shorter
  than the buffer or containing NUL bytes.
- If one process fails before opening the FIFO (e.g. missing input file), the other one would block in `open()`
  forever. The launcher waits with `waitpid(-1)` and sends `SIGTERM` to the other child as soon as one fails (never to
  a PID it already reaped), then cleans up.
- The producer ignores `SIGPIPE`, so a dead consumer shows up as a normal `EPIPE` error.

## Usage

```bash
make            # builds build/producer, build/consumer, build/launcher
make test       # unit test + end-to-end tests

# one command, the launcher starts both processes
build/launcher input.bin output.bin

# or by hand, in two terminals (the order does not matter)
mkfifo /tmp/demo.fifo
build/consumer /tmp/demo.fifo output.bin
build/producer /tmp/demo.fifo input.bin
```

## Files

- `src/ipc_io.[ch]` - `write_all()` and `copy_fd()`
- `src/producer.c` - file to FIFO
- `src/consumer.c` - FIFO to file
- `src/launcher.c` - creates the FIFO, starts and watches both processes, cleans up
- `tests/test_ipc_io.c` - unit test of the copy loop for sizes 0, 1, chunk-1, chunk, chunk+1 and 1 MiB+13
- `tests/e2e.sh` - launcher on 5 files (empty, text, binary with NULs, 100 003 bytes, 1 MiB+), a hand-made FIFO,
  missing input with a clean-up check, usage errors; everything runs under `timeout`

`make unit` also passes on Windows (MinGW). The FIFO and `fork` parts need a POSIX system, they run in CI on Ubuntu.
