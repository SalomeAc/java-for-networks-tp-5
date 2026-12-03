# Java for Networks - TP5: Multithreaded TCP Server

## Lab Overview

This practical work focuses on the implementation and evaluation of multithreaded TCP servers in Java.

The main objective is to understand concurrent client handling, thread safety, resource management, and the performance differences between a thread-per-client architecture and a fixed thread pool.

## Technologies and Tools

- Java
- TCP sockets
- Java Threads and Runnable
- AtomicInteger
- ExecutorService
- Ncat
- PowerShell
- Git and GitHub

## Project Structure

The project is organized into folders corresponding to the different steps of the practical work.

| Step | Description |
|------|-------------|
| Step 1 | Limitations of a single-threaded TCP server |
| Step 2 | Thread creation and thread states |
| Step 3 | Thread implementation using Runnable |
| Step 4 | Implementation of ConnectionThread |
| Step 5 | Implementation of a multithreaded TCP server |
| Step 6 | Single-client connection and echo test |
| Step 7 | Concurrent client connections and disconnections |
| Step 8 | Implementation of shared counters |
| Step 9 | Load testing and race condition identification |
| Step 10 | Thread safety using AtomicInteger |
| Step 11 | Theoretical questions about thread safety |
| Step 12 | Implementation of a fixed thread pool |
| Step 13 | Analysis of thread pool capacity and waiting clients |
| Step 14 | Graceful server shutdown |
| Step 15 | Performance comparison between both architectures |

## Main Features

- Concurrent TCP client connections.
- Unique client identifiers.
- Echo communication using UTF-8 encoding.
- Client connection and disconnection logging.
- Thread-safe shared counters.
- Automatic socket and stream cleanup.
- Configurable load testing.
- Fixed thread pool architecture.
- Graceful server shutdown.
- Thread and Java heap memory statistics.

## Compilation and Execution

### Thread-per-client Server

Navigate to the corresponding directory:

```powershell
cd Step15/ThreadPerClient
```

Compile the Java files:

```powershell
javac MultithreadedTCPServer.java ConnectionThread.java LoadTestClient.java
```

Start the server:

```powershell
java -cp . MultithreadedTCPServer 8080
```

Connect a client using Ncat:

```powershell
ncat localhost 8080
```

Type `quit` to disconnect the client.

### Thread Pool Server

From the repository root:

```powershell
cd Step15/ThreadPool
```

Compile the Java files:

```powershell
javac ThreadPoolTCPServer.java ClientHandler.java LoadTestClient.java
```

Start the server:

```powershell
java -cp . ThreadPoolTCPServer 8080
```

The server uses a fixed pool of 10 worker threads in Step 15.

Type `stop` in the server console to initiate graceful shutdown.

The server stops accepting new connections and waits for submitted client tasks to finish before terminating.

## Thread Safety

The initial implementation uses shared integer counters.

During concurrent load testing, race conditions may occur because incrementing or decrementing an integer is not an atomic operation.

This issue is resolved using `AtomicInteger` and its methods:

- `incrementAndGet()`
- `decrementAndGet()`
- `get()`

## Load Testing

The `LoadTestClient` class creates multiple concurrent clients, sends messages to the server, reads the corresponding echoes, and measures the total execution time.

For Step 15, run the following command in a separate terminal:

```powershell
java -cp . LoadTestClient 127.0.0.1 8080 200 1000
```

Test configuration:

- Number of clients: 200
- Messages per client: 1000
- Expected total messages: 200000
- Thread pool size: 10
- Requested TCP backlog: 500

The TCP backlog was increased to avoid connection refusals during simultaneous connection attempts.

## Performance Results

| Metric | Thread-per-client | Thread pool |
|--------|------------------:|------------:|
| Number of clients | 200 | 200 |
| Messages per client | 1000 | 1000 |
| Total messages received | 200000 | 200000 |
| Active clients after the test | 0 | 0 |
| Maximum worker thread capacity | 200 | 10 |
| Observed active thread count | 201 | 12 |
| Final Java heap memory usage | 138178 KB | 65458 KB |
| Test duration | 4875 ms | 4538 ms |

In the initial successful comparison, the thread pool server completed the test with approximately 52.6% less final Java heap memory usage and a 6.9% shorter execution time.

The maximum of 201 active threads for the thread-per-client server was measured during an additional test with output redirected to a log file.

This additional test produced:

- Maximum active threads: 201
- Total messages received: 200000
- Final Java heap memory usage: 44652 KB
- Test duration: 5249 ms

The measured heap memory and execution time may vary depending on garbage collection, thread scheduling, and logging conditions.

The memory measurement represents Java heap usage rather than the total memory consumed by the Java process.

## Architecture Comparison

### Thread-per-client

Advantages:

- Simple implementation.
- Each connected client has a dedicated thread.
- Suitable for a small number of simultaneous clients.

Disadvantages:

- High number of threads when many clients connect.
- Increased memory consumption and scheduling overhead.
- Limited scalability.

### Thread Pool

Advantages:

- Limited number of worker threads.
- Thread reuse.
- Better control of system resources.
- Improved scalability.

Disadvantages:

- Clients may wait when all worker threads are busy.
- Long-lived connections can occupy all available workers.

For 10 clients, a thread-per-client architecture is a reasonable choice because of its simplicity.

For 10000 clients, a thread pool is preferable to creating 10000 dedicated platform threads. However, a production server would also require appropriate queue limits, connection management, and potentially non-blocking I/O.

## Conclusion

This practical work demonstrates how multithreading improves TCP server concurrency and how atomic operations prevent race conditions.

The experimental results illustrate the benefits of thread pools in controlling the number of worker threads and managing resources.

Graceful shutdown also ensures that submitted client tasks can finish before the server terminates.
