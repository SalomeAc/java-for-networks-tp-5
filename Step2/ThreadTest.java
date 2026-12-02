
/**
 * Thread test (TP 5, Step 2).
 * <p>
 * Demonstrates concurrent execution and thread lifecycle states
 * using multiple threads.
 */
public class ThreadTest extends Thread {

    /** Counter associated with each thread. */
    private int counter = 0;

    /**
     * Executes the thread's task.
     * Displays the thread name and counter every 100 milliseconds
     * until the thread is interrupted.
     */
    @Override
    public void run() {
        while (true) {
            System.out.println(getName() + ": " + counter++);

            try {
                sleep(100);
            } catch (InterruptedException e) {
                return;
            }
        }
    }

    /**
     * Creates three independent threads and demonstrates
     * the lifecycle states of the first thread.
     *
     * @param args command-line arguments (not used)
     * @throws InterruptedException if the main thread is interrupted
     */
    public static void main(String[] args)
            throws InterruptedException {

        ThreadTest thread1 = new ThreadTest();
        ThreadTest thread2 = new ThreadTest();
        ThreadTest thread3 = new ThreadTest();

        System.out.println("Before start(): " + thread1.getState());

        thread1.start();

        System.out.println("After start(): " + thread1.getState());

        thread2.start();
        thread3.start();

        Thread.sleep(1000);

        thread1.interrupt();
        thread2.interrupt();
        thread3.interrupt();

        thread1.join();
        thread2.join();
        thread3.join();

        System.out.println("After interrupt() and join(): "
                + thread1.getState());
    }
}
