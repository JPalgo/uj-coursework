# c-systems: producer/consumer over a named pipe

Two independent processes exchange a file through a **named pipe (FIFO)**. POSIX only; built and tested on Linux (or WSL).

## The IPC mechanism

A FIFO is a pipe with a name in the file system. Unlike an anonymous `pipe()`, the two ends do not have to be
related processes: any process that knows the path can open it.

```mermaid
sequenceDiagram
    participant L as launcher
    participant P as producer
    participant K as consumer
    L->>L: mkdtemp() + mkfifo(dir/pipe)
    L->>P: fork + exec producer dir/pipe input
    L->>K: fork + exec consumer dir/pipe output
    P->>P: open(input), open(FIFO, O_WRONLY) blocks
    K->>K: open(output), open(FIFO, O_RDONLY) blocks
    Note over P,K: both opens complete once both ends exist
    loop For each chunk of the input
        P->>K: write(chunk) via FIFO
        K->>K: write(chunk) to output file
    end
    P->>P: close(FIFO) delivers EOF
    K->>K: read() returns 0, close(output)
    P-->>L: exit status
    K-->>L: exit status
    L->>L: unlink(FIFO), rmdir(dir)
```

Key points:

- **Blocking open as synchronisation.** `open(O_WRONLY)` on a FIFO blocks until a reader opens it, and vice versa, so no extra handshake is needed.
- **EOF by closing.** When the producer closes its end and the pipe is drained, the consumer's `read()` returns 0. No length prefix or sentinel byte is needed, so any binary content works.
- **Byte-exact copying.** `copy_fd()` writes only the bytes `read()` returned and `write_all()` retries short writes and `EINTR`. (The first version wrote a fixed 1024-byte buffer for every line and printed it with `fputs`, which corrupted anything shorter than the buffer or containing NULs.)
- **Failure handling.** If one process fails before opening the FIFO (for example a missing input file), the other would block forever in `open()`. The launcher waits with `waitpid(-1)`, sends `SIGTERM` to the survivor as soon as either child fails (never to an already reaped PID), then removes the FIFO and its temporary directory.
- **`SIGPIPE` ignored in the producer**, so a vanished consumer shows up as a normal `EPIPE` error message.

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

| File | Role |
|---|---|
| `src/ipc_io.[ch]` | `write_all()` and `copy_fd()`: the only code that touches bytes |
| `src/producer.c` | file to FIFO |
| `src/consumer.c` | FIFO to file |
| `src/launcher.c` | creates the FIFO, spawns and supervises both processes, cleans up |
| `tests/test_ipc_io.c` | unit test of the copy loop on awkward sizes (0, 1, chunk-1, chunk, chunk+1, 1 MiB+13) |
| `tests/e2e.sh` | launcher on 5 files (empty, text, binary with NULs, 100 003 bytes, 1 MiB+), hand-made FIFO, missing-input failure with clean-up check, usage errors; every run under `timeout` |

## Testing status

`make unit` was run locally on Windows (MinGW) and passes. The FIFO, `fork` and `waitpid` parts need a POSIX
system; they are exercised by `make test` in the GitHub Actions workflow on Ubuntu (gcc and clang).
