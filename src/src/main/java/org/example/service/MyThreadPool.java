package org.example.service;

public interface MyThreadPool {
    void submit(Runnable task) throws InterruptedException;
    void shutDown();
}
