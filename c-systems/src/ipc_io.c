#include "ipc_io.h"

#include <errno.h>
#include <unistd.h>

int write_all(int fd, const void *buf, size_t len)
{
    const char *p = buf;

    while (len > 0) {
        ssize_t n = write(fd, p, len);
        if (n < 0) {
            if (errno == EINTR) {
                continue;
            }
            return -1;
        }
        p += n;
        len -= (size_t)n;
    }
    return 0;
}

int copy_fd(int in_fd, int out_fd, unsigned long long *copied)
{
    char buffer[IPC_CHUNK_SIZE];
    unsigned long long total = 0;

    for (;;) {
        ssize_t n = read(in_fd, buffer, sizeof buffer);
        if (n < 0) {
            if (errno == EINTR) {
                continue;
            }
            return -1;
        }
        if (n == 0) {
            break; /* end of file: the writer closed its end */
        }
        if (write_all(out_fd, buffer, (size_t)n) != 0) {
            return -1;
        }
        total += (unsigned long long)n;
    }

    if (copied != NULL) {
        *copied = total;
    }
    return 0;
}
