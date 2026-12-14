/*
 * consumer: reads bytes from a named pipe (FIFO) until end-of-file and stores them in a file.
 *
 *   usage: consumer <fifo> <output-file>
 */
#include <errno.h>
#include <fcntl.h>
#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <unistd.h>

#include "ipc_io.h"

int main(int argc, char **argv)
{
    if (argc != 3) {
        fprintf(stderr, "usage: %s <fifo> <output-file>\n", argv[0]);
        return 2;
    }
    const char *fifo_path = argv[1];
    const char *output_path = argv[2];

    int out_fd = open(output_path, O_WRONLY | O_CREAT | O_TRUNC, 0644);
    if (out_fd < 0) {
        fprintf(stderr, "consumer: cannot open %s: %s\n", output_path, strerror(errno));
        return 1;
    }

    int fifo_fd = open(fifo_path, O_RDONLY); /* blocks until the producer opens its end */
    if (fifo_fd < 0) {
        fprintf(stderr, "consumer: cannot open FIFO %s: %s\n", fifo_path, strerror(errno));
        close(out_fd);
        return 1;
    }

    unsigned long long received = 0;
    int rc = copy_fd(fifo_fd, out_fd, &received);
    if (rc != 0) {
        fprintf(stderr, "consumer: transfer failed: %s\n", strerror(errno));
    }

    close(fifo_fd);
    if (close(out_fd) != 0) {
        fprintf(stderr, "consumer: closing %s failed: %s\n", output_path, strerror(errno));
        rc = -1;
    }

    if (rc != 0) {
        return 1;
    }
    printf("consumer: received %llu bytes\n", received);
    return 0;
}
