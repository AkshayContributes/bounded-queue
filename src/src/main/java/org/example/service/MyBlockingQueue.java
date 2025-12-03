package org.example.service;

public interface MyBlockingQueue<T> {
    int getCapacity();

    void put(T process) throws InterruptedException;

    int getSize();

    T take() throws InterruptedException;
}
