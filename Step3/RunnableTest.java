
/**
 * Runnable test (TP 5, Step 3).
 * <p>
 * Demonstrates concurrent execution using the Runnable interface
 * instead of extending the Thread class.
 */
public class RunnableTest implements Runnable {

    /** Counter associated with each task. */
    private int counter = 0;

    /**
     * Executes the task and displays the current thread name
     * and counter every 100 milliseconds until interrupted.
     */
    @Override
    public void run() {
        while (true) {
            System.out.println(
                    Thread.currentThread().getName() + ": " + counter++);

            try {
                Thread.sleep(100);
            } catch (InterruptedException e) {
                return;
            }
        }
    }

    /**
     * Creates and starts three threads using Runnable instances.
     *
     * @param args command-line arguments (not used)
     */
    public static void main(String[] args) {

        new Thread(new RunnableTest()).start();
        new Thread(new RunnableTest()).start();
        new Thread(new RunnableTest()).start();
    }
}
