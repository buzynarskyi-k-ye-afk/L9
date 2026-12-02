package task1;

import java.util.concurrent.locks.Lock;

public class Bank {

    public boolean transfer(Account from, Account to, int amount) {
        if (from == to || amount <= 0) {
            return false;
        }

        Lock first = from.getId() < to.getId() ? from.getLock() : to.getLock();
        Lock second = from.getId() < to.getId() ? to.getLock() : from.getLock();

        first.lock();
        try {
            second.lock();
            try {
                if (from.getBalance() < amount) {
                    return false;
                }
                from.withdraw(amount);
                to.deposit(amount);
                return true;
            } finally {
                second.unlock();
            }
        } finally {
            first.unlock();
        }
    }
}
