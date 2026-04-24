public class DynamicScalingExample {

    // Task that performs heavy computation
    static class MathTask implements Runnable {
        private final int taskId;

        public MathTask(int taskId) {
            this.taskId = taskId;
        }

        @Override
        public void run() {
            long sum = 0;
            for (int i = 0; i < 10_000_000; i++) {
                sum += (long) i * i * i + (long) i * taskId;
            }
            // Optional: print to verify (can slow performance)
            // System.out.println("Task " + taskId + " finished with sum: " + sum);
        }
    }

    // Method to run tasks with given thread count
    public static long runWithThreads(int threadCount) throws InterruptedException {
        Thread[] threads = new Thread[threadCount];

        long startTime = System.currentTimeMillis();

        // Create and start threads
        for (int i = 0; i < threadCount; i++) {
            threads[i] = new Thread(new MathTask(i));
            threads[i].start();
        }

        // Wait for all threads to finish
        for (Thread t : threads) {
            t.join();
        }

        long endTime = System.currentTimeMillis();
        return endTime - startTime;
    }

    public static void main(String[] args) throws InterruptedException {

        // 1. Retrieve number of logical processors
        int coreCount = Runtime.getRuntime().availableProcessors();
        System.out.println("Available cores: " + coreCount);

        // 2. Run with 1 thread
        long timeSingle = runWithThreads(1);
        System.out.println("Time with 1 thread: " + timeSingle + " ms");

        // 3. Run with max available cores
        long timeMulti = runWithThreads(coreCount);
        System.out.println("Time with " + coreCount + " threads: " + timeMulti + " ms");

        // 4. Comparison
        System.out.println("\nPerformance Improvement: " +
                (double) timeSingle / timeMulti + "x faster");
    }
}
