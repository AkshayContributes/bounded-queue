package org.example.service;

import java.util.logging.Logger;

public class MyThreadPoolImpl implements MyThreadPool {

    private final MyBlockingQueue<Runnable> queue;
    private final Thread[] workers;
    private volatile boolean running = true;

    private static final Logger logger = Logger.getLogger("org.example.service.MyThreadPoolImpl");
    public MyThreadPoolImpl(int workerCount, int queueCapacity) {
        this.queue = new MyBlockingQueueImpl<>(queueCapacity);
        this.workers = new Thread[workerCount];

        for(int i = 0; i<workerCount; i++) {
            workers[i] = new Thread(() -> {
                while(true) {
                    try {
                        if(!running && queue.getSize() ==0) {
                            break;
                        }

                        Runnable task = queue.take();
                        task.run();
                    }catch (InterruptedException e) {


                       if(!running && queue.getSize() == 0) {
                           break;
                       }
                    } catch (Throwable t) {
                        logger.warning("Bad task received");
                    }
                }
            }, "worker-"+i);

            workers[i].start();
        }
    }

    @Override
    public void submit(Runnable task) throws InterruptedException {
        if(!running) {
            throw new IllegalStateException("Pool is shutting down");
        }

        queue.put(task);
    }

    @Override
    public void shutDown() {
        running = false;
        for(Thread worker: this.workers) {
            worker.interrupt();
        }

    }
}
