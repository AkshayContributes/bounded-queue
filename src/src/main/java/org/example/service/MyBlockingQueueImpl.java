package org.example.service;

import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;
import java.util.logging.Logger;

public class MyBlockingQueueImpl<T> implements MyBlockingQueue<T> {
    private final int capacity;
    private int size;
    private int head;
    private int tail;
    private final T[] items;


    private final ReentrantLock lock = new ReentrantLock();
    private final Condition notFull = lock.newCondition();
    private final Condition notEmpty = lock.newCondition();
    private static final Logger logger = Logger.getLogger("org.example.service.MyBlockingQueueImpl");


    @SuppressWarnings("unchecked")
    public MyBlockingQueueImpl(int capacity) {
        if(capacity <= 0) {
            throw new IllegalArgumentException("Capacity must be greater than 0");
        }
        this.capacity = capacity;
        this.size = 0;
        this.items = (T[]) new Object[capacity];
        this.head = 0;
        this.tail = 0;
    }

    @Override
    public int getCapacity() {
        return this.capacity;
    }

    @Override
    public void put(T process) throws InterruptedException{
        if(process == null) {
            throw new NullPointerException("Null process passed");
        }
        lock.lock();
        try {
            while (size == capacity) {
                logger.info("Queue at full capacity, blocking more requests");
                notFull.await();
            }

            items[tail] = process;
            tail = (tail + 1) % capacity;
            this.size+= 1;
            notEmpty.signal();
        } finally {
            lock.unlock();
        }
    }

    public T take() throws InterruptedException {
        lock.lock();
        try {
            while(size == 0) {
                notEmpty.await();
            }

            T value = items[head];
            items[head] = null;
            head = (head + 1) % capacity;
            size--;
            notFull.signal();
            return value;
        } finally {
            lock.unlock();
        }
    }



    @Override
    public int getSize() {
        lock.lock();
        try {
            return this.size;
        } finally {
            lock.unlock();
        }
    }
}
