import java.util.concurrent.atomic.AtomicInteger;

public class BufferPipelineApp {
    public static void main(String[] args) throws InterruptedException {
        final int QUEUE_SIZE = 20;
        final int MESSAGES_TO_READ = 100;

        CircularQueue<String> rawQueue = new CircularQueue<>(QUEUE_SIZE);
        CircularQueue<String> processedQueue = new CircularQueue<>(QUEUE_SIZE);
        AtomicInteger sequence = new AtomicInteger(1);

        for (int i = 1; i <= 5; i++) {
            final int id = i;
            Thread generator = new Thread(() -> {
                try {
                    while (!Thread.currentThread().isInterrupted()) {
                        int number = sequence.getAndIncrement();
                        String text = "Потік No " + id + " згенерував повідомлення " + number;
                        rawQueue.pushItem(text);
                        Thread.sleep(15);
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }, "Generator-" + id);

            generator.setDaemon(true);
            generator.start();
        }

        for (int i = 1; i <= 2; i++) {
            final int id = i;
            Thread mover = new Thread(() -> {
                try {
                    while (!Thread.currentThread().isInterrupted()) {
                        String input = rawQueue.popItem();
                        String output = "Потік No " + id + " переклав повідомлення (" + input + ")";
                        processedQueue.pushItem(output);
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }, "Translator-" + id);

            mover.setDaemon(true);
            mover.start();
        }

        for (int i = 1; i <= MESSAGES_TO_READ; i++) {
            String finalMsg = processedQueue.popItem();
            System.out.printf("%3d | %s%n", i, finalMsg);
        }

        System.out.println("Усі 100 повідомлень оброблено. Роботу програми завершено.");
    }
}
