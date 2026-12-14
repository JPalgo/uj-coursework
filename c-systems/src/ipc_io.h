#ifndef IPC_IO_H
#define IPC_IO_H

#include <stddef.h>
#include <sys/types.h>

/* Size of the buffer used when moving data between file descriptors. */
#define IPC_CHUNK_SIZE 4096

/*
 * Writes exactly `len` bytes to `fd`, retrying after short writes and EINTR.
 * Returns 0 on success, -1 on error (errno is set by the failing write).
 */
int write_all(int fd, const void *buf, size_t len);

/*
 * Copies everything readable from `in_fd` to `out_fd` until end of file.
 * Only the bytes that were actually read are written, so binary data
 * (including NUL bytes) and files whose size is not a multiple of the chunk
 * size are transferred exactly.
 *
 * On success returns 0 and stores the number of bytes copied in `*copied`
 * (if not NULL). On error returns -1.
 */
int copy_fd(int in_fd, int out_fd, unsigned long long *copied);

#endif /* IPC_IO_H */
