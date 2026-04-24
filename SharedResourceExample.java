public class SharedResourceExample {

    // 1. Shared Buffer
    static class SharedResource {
        private int value;
        private boolean bChanged = false;

        // 2. Consumer method (get)
        public synchronized int get() {
            while (!bChanged) {
                try {
                    wait(); // wait until producer sets value
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    System.out.println("Consumer interrupted");
                }
            }

            bChanged = false; // mark as consumed
            notify(); // wake up producer

            return value;
        }

        // 3. Producer method (set)
        public synchronized void set(int value) {
            while (bChanged) {
                try {
                    wait(); // wait until value is consumed
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    System.out.println("Producer interrupted");
                }
            }

            this.value = value;
            bChanged = true; // mark as produced

            notify(); // wake up consumer
        }
    }

    // Producer thread
    static class Producer implements Runnable {
        private final SharedResource resource;

        public Producer(SharedResource resource) {
            this.resource = resource;
        }

        @Override
        public void run() {
            for (int i = 1; i <= 5; i++) {
                resource.set(i);
                System.out.println("Produced: " + i);
            }
        }
    }

    // Consumer thread
    static class Consumer implements Runnable {
        private final SharedResource resource;

        public Consumer(SharedResource resource) {
            this.resource = resource;
        }

        @Override
        public void run() {
            for (int i = 1; i <= 5; i++) {
                int value = resource.get();
                System.out.println("Consumed: " + value);
            }
        }
    }

    public static void main(String[] args) throws InterruptedException {

        SharedResource resource = new SharedResource();

        Thread producer = new Thread(new Producer(resource));
        Thread consumer = new Thread(new Consumer(resource));

        producer.start();
        consumer.start();

        // Wait for both to finish
        producer.join();
        consumer.join();

        System.out.println("Execution finished.");
    }
}

