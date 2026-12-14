/*
 * producer: reads a file and pushes its bytes into a named pipe (FIFO).
 *
 *   usage: producer <fifo> <input-file>
 *
 * Opening the FIFO for writing blocks until a consumer has opened it for
 * reading; closing it at the end is what signals end-of-file to the consumer.
 */
#include <errno.h>
#include <fcntl.h>
#include <signal.h>
#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <unistd.h>

#include "ipc_io.h"

int main(int argc, char **argv)
{
    if (argc != 3) {
        fprintf(stderr, "usage: %s <fifo> <input-file>\n", argv[0]);
        return 2;
    }
    const char *fifo_path = argv[1];
    const char *input_path = argv[2];

    /* If the consumer dies, report EPIPE from write() instead of being killed silently. */
    signal(SIGPIPE, SIG_IGN);

    /* Open the input first: failing here must not leave the consumer waiting on a half-open pipe longer than needed. */
    int in_fd = open(input_path, O_RDONLY);
    if (in_fd < 0) {
        fprintf(stderr, "producer: cannot open %s: %s\n", input_path, strerror(errno));
        return 1;
    }

    int fifo_fd = open(fifo_path, O_WRONLY); /* blocks until the consumer opens its end */
    if (fifo_fd < 0) {
        fprintf(stderr, "producer: cannot open FIFO %s: %s\n", fifo_path, strerror(errno));
        close(in_fd);
        return 1;
    }

    unsigned long long sent = 0;
    int rc = copy_fd(in_fd, fifo_fd, &sent);
    if (rc != 0) {
        fprintf(stderr, "producer: transfer failed: %s\n", strerror(errno));
    }

    close(in_fd);
    close(fifo_fd); /* delivers EOF to the consumer */

    if (rc != 0) {
        return 1;
    }
    printf("producer: sent %llu bytes\n", sent);
    return 0;
}
