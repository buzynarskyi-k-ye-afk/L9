package task1;

import java.util.Random;
import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.atomic.AtomicInteger;

public class Main {
    private static final int ACCOUNTS = 100;
    private static final int THREADS = 2000;
    private static final int TRANSFERS_PER_THREAD = 100;

    public static void main(String[] args) throws InterruptedException {
        Random random = new Random();
        Account[] accounts = new Account[ACCOUNTS];
        for (int i = 0; i < ACCOUNTS; i++) {
            accounts[i] = new Account(i, random.nextInt(10_001));
        }

        ForkJoinPool pool = ForkJoinPool.commonPool();
        long totalBefore = pool.invoke(new TotalBalanceTask(accounts, 0, ACCOUNTS));
        System.out.println("Рахунків: " + ACCOUNTS);
        System.out.println("Сума грошей до переказів: " + totalBefore);

        Bank bank = new Bank();
        AtomicInteger done = new AtomicInteger();
        AtomicInteger rejected = new AtomicInteger();
        Thread[] threads = new Thread[THREADS];

        long start = System.nanoTime();
        for (int i = 0; i < THREADS; i++) {
            threads[i] = new Thread(() -> {
                Random threadRandom = new Random();
                for (int j = 0; j < TRANSFERS_PER_THREAD; j++) {
                    int fromIndex = threadRandom.nextInt(ACCOUNTS);
                    int toIndex = threadRandom.nextInt(ACCOUNTS - 1);
                    if (toIndex >= fromIndex) {
                        toIndex++;
                    }
                    Account from = accounts[fromIndex];
                    Account to = accounts[toIndex];
                    int amount = threadRandom.nextInt(1000) + 1;
                    if (bank.transfer(from, to, amount)) {
                        done.incrementAndGet();
                    } else {
                        rejected.incrementAndGet();
                    }
                }
            });
            threads[i].start();
        }
        for (Thread thread : threads) {
            thread.join();
        }
        long timeMs = (System.nanoTime() - start) / 1_000_000;

        long totalAfter = pool.invoke(new TotalBalanceTask(accounts, 0, ACCOUNTS));
        int negative = 0;
        for (Account account : accounts) {
            if (account.getBalance() < 0) {
                negative++;
            }
        }

        System.out.println("Потоків: " + THREADS + ", спроб переказу в кожному: " + TRANSFERS_PER_THREAD);
        System.out.println("Виконано переказів: " + done.get() + ", відхилено через нестачу коштів: " + rejected.get());
        System.out.println("Час виконання: " + timeMs + " мс");
        System.out.println("Сума грошей після переказів: " + totalAfter);
        System.out.println("Рахунків з від'ємним балансом: " + negative);
        System.out.println(totalBefore == totalAfter ? "Суми збігаються." : "Суми НЕ збігаються!");
    }
}
