## Step1
a. Where does the server block: in accept(), or in the loop that reads the lines of the first client?

In the loop that reads the lines of the first client, on `readLine()`. It only goes back to `accept()` when the first client leaves.

b. What happens to the second client: is its connection refused, accepted, or waiting?

It is accepted by the operating system and waits. The OS does the three-way handshake and keeps the connection in the backlog of the `ServerSocket` until the program calls `accept()`. `netstat` shows it as `ESTABLISHED`. Connections are only refused when the backlog is full.

c. Does the waiting server use the CPU? How can you check it?

No. A thread blocked in `readLine()` is put to sleep by the OS until data arrives. We checked it with `Get-Process java` on Windows. The CPU time of the server barely changed while it was waiting.

## Step2
a. In which order do the messages of the different threads appear? Is it always the same?

The threads print at the same time, but the order changes from one round to the next. It is decided by the scheduler of the OS, so it can't be predicted.

b. What happens if you call run() instead of start()? Why?

Only the first thread prints, and its counter never stops. `run()` is then a normal method call executed by the main thread, so no new thread is created. Since the loop is infinite, the main thread never reaches the other objects.

c. Display the state of a thread before start(), just after, and after calling interrupt() and join() on it.

`NEW` before `start()`, `RUNNABLE` just after (then `TIMED_WAITING` while it sleeps), and `TERMINATED` after `interrupt()` and `join()`.

## Step3
What is the advantage of this approach?

A Java class can only extend one class, so a class that implements `Runnable` is still free to extend another one. It also separates the task from the thread that runs it, so the same `Runnable` can be given to a thread pool.

## Step4
Why must cleanup() be called in a finally block?

The loop can end with `quit`, with the end of the stream, or with an exception. The `finally` block runs in all three cases. Without it, an exception would skip the cleanup, and the socket would stay open (connection left in `CLOSE_WAIT`). With one thread per client, these leaks would add up.

## Step9
Run the test several times: are the values always correct? Explain what happens with totalMessages++ executed by two threads at the same time.

No. `activeClients` was 0, but `totalMessages` was 49,988, 49,982 and 49,987 instead of 50,000. `totalMessages++` is done in three steps: read, add 1, write. If two threads read the same value (100), both write 101 and one increment is lost. This is a race condition, and the number of lost increments depends on the scheduling.

## Step10
Give another way to fix it.

Put the increments and decrements in `synchronized` methods, so only one thread at a time can execute them. `AtomicInteger` is lighter, since it uses a processor instruction instead of a lock.

## Step11
a. Why was it safe to use a plain int for nextClientId in Step 5? In the constructor of ConnectionThread? In run()?

In Step 5 it is only modified by the main thread, and a race condition needs two threads modifying the same variable. It would still be safe in the constructor, since a constructor runs in the thread that calls `new`, which is the main thread. It would not be safe in `run()`, which runs in each worker thread, so two clients could get the same ID.

b. Why is Thread.activeCount() only an estimate of the number of clients connected?

It counts threads, not clients. It includes the main thread and other threads of the program, a thread can still be running `cleanup()` after its client has left, and the number changes while it is being counted. The Javadoc itself calls it an estimate.

## Step13
With a pool of 3 threads, connect 5 clients. What happens to the fourth and the fifth? When are they served? Compare with the server of Step 5.

They are accepted by the main thread, but their task waits in the queue of the pool because the 3 threads are busy. They get no welcome message and no echo. Each one is served as soon as a thread is free, in order of arrival, and the lines they sent while waiting are not lost. With the server of Step 5, all five would be served immediately, each with its own thread.

## Step15
Compare the number of threads, the memory used and the total duration of the test. Which architecture would you choose for 10 clients? For 10 000?

| | Thread per client | Pool of 10 |
|---|---|---|
| Maximum number of threads | 201 | 12 |
| Memory used at the end | 44,652 and 138,178 KB | 65,458 KB |
| Duration | 4875 ms | 4538 ms |

The pool used far fewer threads and was a little faster, since fewer threads compete for the CPU. The memory values are not conclusive, because they depend on when the garbage collector runs, and `totalMemory() - freeMemory()` only measures the heap, not the thread stacks (about 1 MB each).

For 10 clients, one thread per client, since it is simpler and no client waits. For 10,000, a thread pool, since 10,000 threads would need about 10 GB of stack, the OS limits the number of threads, and switching between them wastes CPU time. With long connections, a real server would rather use non-blocking I/O (`java.nio`) or the virtual threads of Java 21.