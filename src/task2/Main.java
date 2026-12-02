package task2;

public class Main {
    private static final int PRODUCERS = 5;
    private static final int TRANSLATORS = 2;
    private static final int MESSAGES = 100;
    private static final int CAPACITY = 10;

    public static void main(String[] args) throws InterruptedException {
        RingBuffer<String> generated = new RingBuffer<>(CAPACITY);
        RingBuffer<String> translated = new RingBuffer<>(CAPACITY);

        for (int i = 1; i <= PRODUCERS; i++) {
            int number = i;
            Thread producer = new Thread(() -> {
                int counter = 1;
                try {
                    while (true) {
                        generated.put("Потік № " + number + " згенерував повідомлення " + counter);
                        counter++;
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            });
            producer.setDaemon(true);
            producer.start();
        }

        for (int i = 1; i <= TRANSLATORS; i++) {
            int number = PRODUCERS + i;
            Thread translator = new Thread(() -> {
                try {
                    while (true) {
                        String message = generated.take();
                        translated.put("Потік № " + number + " переклав повідомлення (" + message + ")");
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            });
            translator.setDaemon(true);
            translator.start();
        }

        for (int i = 1; i <= MESSAGES; i++) {
            System.out.println(i + ". " + translated.take());
        }
        System.out.println("Головний потік прочитав " + MESSAGES + " повідомлень і завершує роботу.");
    }
}
