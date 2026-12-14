/*
 * launcher: sets up the IPC channel and runs producer and consumer as two separate processes.
 *
 *   usage: launcher <input-file> <output-file>
 *
 * 1. creates a private temporary directory and a FIFO inside it (mkdtemp + mkfifo),
 * 2. fork()s twice and exec()s ./producer and ./consumer (located next to this executable),
 * 3. waits for both; if either fails, the other is terminated so nothing blocks forever on the FIFO,
 * 4. removes the FIFO and the temporary directory.
 *
 * Exit status is 0 only if both children exited with status 0.
 */
#include <errno.h>
#include <signal.h>
#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <sys/stat.h>
#include <sys/types.h>
#include <sys/wait.h>
#include <unistd.h>

#define PATH_MAX_LEN 4096

/* Writes "<directory of argv0>/<name>" into `out`. */
static int sibling_path(char *out, size_t size, const char *argv0, const char *name)
{
    const char *slash = strrchr(argv0, '/');
    int n;

    if (slash == NULL) {
        n = snprintf(out, size, "./%s", name);
    } else {
        n = snprintf(out, size, "%.*s/%s", (int)(slash - argv0), argv0, name);
    }
    return (n < 0 || (size_t)n >= size) ? -1 : 0;
}

static pid_t spawn(const char *program, const char *arg1, const char *arg2)
{
    pid_t pid = fork();

    if (pid < 0) {
        perror("launcher: fork");
        return -1;
    }
    if (pid == 0) {
        execl(program, program, arg1, arg2, (char *)NULL);
        fprintf(stderr, "launcher: cannot exec %s: %s\n", program, strerror(errno));
        _exit(127);
    }
    return pid;
}

static int succeeded(int status)
{
    return WIFEXITED(status) && WEXITSTATUS(status) == 0;
}

int main(int argc, char **argv)
{
    if (argc != 3) {
        fprintf(stderr, "usage: %s <input-file> <output-file>\n", argv[0]);
        return 2;
    }

    char producer_path[PATH_MAX_LEN];
    char consumer_path[PATH_MAX_LEN];
    if (sibling_path(producer_path, sizeof producer_path, argv[0], "producer") != 0
        || sibling_path(consumer_path, sizeof consumer_path, argv[0], "consumer") != 0) {
        fprintf(stderr, "launcher: path too long\n");
        return 1;
    }

    const char *tmp = getenv("TMPDIR");
    char dir_template[PATH_MAX_LEN];
    char fifo_path[PATH_MAX_LEN];
    if (snprintf(dir_template, sizeof dir_template, "%s/ipc-demo-XXXXXX", tmp != NULL && *tmp != '\0' ? tmp : "/tmp")
        >= (int)sizeof dir_template) {
        fprintf(stderr, "launcher: TMPDIR too long\n");
        return 1;
    }
    if (mkdtemp(dir_template) == NULL) {
        perror("launcher: mkdtemp");
        return 1;
    }
    if (snprintf(fifo_path, sizeof fifo_path, "%s/pipe", dir_template) >= (int)sizeof fifo_path) {
        fprintf(stderr, "launcher: path too long\n");
        rmdir(dir_template);
        return 1;
    }
    if (mkfifo(fifo_path, 0600) != 0) {
        perror("launcher: mkfifo");
        rmdir(dir_template);
        return 1;
    }

    int exit_code = 1;
    pid_t producer = spawn(producer_path, fifo_path, argv[1]);
    pid_t consumer = producer > 0 ? spawn(consumer_path, fifo_path, argv[2]) : -1;

    if (producer > 0 && consumer > 0) {
        int remaining = 2;
        int ok = 1;
        int producer_alive = 1;
        int consumer_alive = 1;

        while (remaining > 0) {
            int status;
            pid_t done = waitpid(-1, &status, 0);

            if (done < 0) {
                if (errno == EINTR) {
                    continue;
                }
                perror("launcher: waitpid");
                ok = 0;
                break;
            }
            remaining--;
            if (done == producer) {
                producer_alive = 0;
            } else if (done == consumer) {
                consumer_alive = 0;
            }
            if (!succeeded(status)) {
                ok = 0;
                /* The survivor may be blocked on the FIFO: stop it (a reaped PID is never signalled). */
                if (producer_alive) {
                    kill(producer, SIGTERM);
                }
                if (consumer_alive) {
                    kill(consumer, SIGTERM);
                }
            }
        }
        exit_code = ok ? 0 : 1;
    } else if (producer > 0) {
        kill(producer, SIGTERM);
        waitpid(producer, NULL, 0);
    }

    unlink(fifo_path);
    rmdir(dir_template);
    return exit_code;
}
