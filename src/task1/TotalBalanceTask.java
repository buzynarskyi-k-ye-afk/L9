package task1;

import java.util.concurrent.RecursiveTask;

public class TotalBalanceTask extends RecursiveTask<Long> {
    private static final int THRESHOLD = 10;

    private final Account[] accounts;
    private final int from;
    private final int to;

    public TotalBalanceTask(Account[] accounts, int from, int to) {
        this.accounts = accounts;
        this.from = from;
        this.to = to;
    }

    @Override
    protected Long compute() {
        if (to - from <= THRESHOLD) {
            long sum = 0;
            for (int i = from; i < to; i++) {
                sum += accounts[i].getBalance();
            }
            return sum;
        }

        int middle = (from + to) / 2;
        TotalBalanceTask left = new TotalBalanceTask(accounts, from, middle);
        TotalBalanceTask right = new TotalBalanceTask(accounts, middle, to);
        left.fork();
        long rightSum = right.compute();
        return left.join() + rightSum;
    }
}
