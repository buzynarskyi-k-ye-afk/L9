package task2;

import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

public class RingBuffer<T> {
    private final Object[] items;
    private int head;
    private int tail;

    private final Lock lock = new ReentrantLock();
    private final Condition notEmpty = lock.newCondition();
    private final Condition notFull = lock.newCondition();

    public RingBuffer(int capacity) {
        items = new Object[capacity + 1];
    }

    private int next(int index) {
        return (index + 1) % items.length;
    }

    public void put(T item) throws InterruptedException {
        lock.lock();
        try {
            while (next(tail) == head) {
                notFull.await();
            }
            items[tail] = item;
            tail = next(tail);
            notEmpty.signal();
        } finally {
            lock.unlock();
        }
    }

    @SuppressWarnings("unchecked")
    public T take() throws InterruptedException {
        lock.lock();
        try {
            while (head == tail) {
                notEmpty.await();
            }
            T item = (T) items[head];
            items[head] = null;
            head = next(head);
            notFull.signal();
            return item;
        } finally {
            lock.unlock();
        }
    }
}
