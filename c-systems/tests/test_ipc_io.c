/*
 * Unit test for copy_fd(): copies buffers of awkward sizes (empty, chunk boundaries, > pipe capacity)
 * between regular files and verifies the bytes survive unchanged, including NUL bytes.
 * Uses only open/read/write so it also builds on non-POSIX hosts.
 */
#include <fcntl.h>
#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <unistd.h>

#include "../src/ipc_io.h"

#ifndef O_BINARY
#define O_BINARY 0
#endif

#define IN_FILE "ipc_test_in.bin"
#define OUT_FILE "ipc_test_out.bin"

static int failures;

#define CHECK(cond, ...)                                                      \
    do {                                                                      \
        if (!(cond)) {                                                        \
            fprintf(stderr, "FAIL %s:%d: ", __FILE__, __LINE__);              \
            fprintf(stderr, __VA_ARGS__);                                     \
            fputc('\n', stderr);                                              \
            failures++;                                                       \
        }                                                                     \
    } while (0)

/* Deterministic pseudo-random bytes (xorshift), with NULs mixed in on purpose. */
static void fill(unsigned char *data, size_t size)
{
    unsigned int state = 2463534242u;
    for (size_t i = 0; i < size; i++) {
        state ^= state << 13;
        state ^= state >> 17;
        state ^= state << 5;
        data[i] = (i % 7 == 0) ? 0 : (unsigned char)(state & 0xFF);
    }
}

static int write_file(const char *path, const unsigned char *data, size_t size)
{
    int fd = open(path, O_WRONLY | O_CREAT | O_TRUNC | O_BINARY, 0644);
    if (fd < 0) {
        return -1;
    }
    int rc = write_all(fd, data, size);
    close(fd);
    return rc;
}

static size_t read_file(const char *path, unsigned char *buf, size_t capacity)
{
    int fd = open(path, O_RDONLY | O_BINARY);
    size_t total = 0;
    ssize_t n;

    if (fd < 0) {
        return (size_t)-1;
    }
    while (total < capacity && (n = read(fd, buf + total, capacity - total)) > 0) {
        total += (size_t)n;
    }
    close(fd);
    return total;
}

static void roundtrip(size_t size)
{
    unsigned char *input = malloc(size + 1);
    unsigned char *output = malloc(size + 1);
    unsigned long long copied = 0;

    CHECK(input != NULL && output != NULL, "out of memory");
    if (input == NULL || output == NULL) {
        free(input);
        free(output);
        return;
    }
    fill(input, size);
    CHECK(write_file(IN_FILE, input, size) == 0, "cannot create %s", IN_FILE);

    int in_fd = open(IN_FILE, O_RDONLY | O_BINARY);
    int out_fd = open(OUT_FILE, O_WRONLY | O_CREAT | O_TRUNC | O_BINARY, 0644);
    CHECK(in_fd >= 0 && out_fd >= 0, "cannot open test files");
    CHECK(copy_fd(in_fd, out_fd, &copied) == 0, "copy_fd failed for size %zu", size);
    close(in_fd);
    close(out_fd);

    CHECK(copied == size, "size %zu: reported %llu bytes", size, copied);
    size_t got = read_file(OUT_FILE, output, size + 1);
    CHECK(got == size, "size %zu: output has %zu bytes", size, got);
    CHECK(size == 0 || memcmp(input, output, size) == 0, "size %zu: content differs", size);

    free(input);
    free(output);
}

int main(void)
{
    const size_t sizes[] = {
        0, 1, 2, IPC_CHUNK_SIZE - 1, IPC_CHUNK_SIZE, IPC_CHUNK_SIZE + 1,
        3 * IPC_CHUNK_SIZE, 100003, 1048576 + 13,
    };

    for (size_t i = 0; i < sizeof sizes / sizeof sizes[0]; i++) {
        roundtrip(sizes[i]);
    }

    /* error path: reading from an invalid descriptor must fail, not report success */
    CHECK(copy_fd(-1, 1, NULL) == -1, "copy_fd(-1, ...) should fail");

    remove(IN_FILE);
    remove(OUT_FILE);

    if (failures != 0) {
        fprintf(stderr, "%d check(s) failed\n", failures);
        return 1;
    }
    printf("test_ipc_io: all checks passed\n");
    return 0;
}
