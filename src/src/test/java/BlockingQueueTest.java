import org.example.service.MyBlockingQueueImpl;
import org.junit.jupiter.api.Test;
import org.example.service.MyBlockingQueue;

import java.util.concurrent.CountDownLatch;

import static org.junit.jupiter.api.Assertions.assertEquals;


public class BlockingQueueTest {

    @Test
    public void createQueue_queueWithCapacityIsCreated(){
        int capacity = 100;
        MyBlockingQueue<String> blockingQueue = new MyBlockingQueueImpl<>(capacity);
        assertEquals(capacity, blockingQueue.getCapacity());
    }

    @Test
    public void concurrentPuts_itemsShouldGetStoredInQueue() throws InterruptedException {
        int threadCount = 100;
        int capacity = 100;

        MyBlockingQueue<String> blockingQueue = new MyBlockingQueueImpl<>(capacity);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(threadCount);

        for (int t = 0; t < threadCount; t++) {
            final int threadId = t;
            Thread worker = new Thread(() -> {
                try {
                    startLatch.await();
                    String processKey = String.format("Putting process %s in the queue", threadId);
                    blockingQueue.put(processKey);
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                } finally {
                    doneLatch.countDown();
                }
            }, "writer-"+t);

            worker.start();
        }

        startLatch.countDown();

        doneLatch.await();

        assertEquals(capacity, blockingQueue.getSize(), "Queue size not equal to full capacity");
    }

    @Test
    public void putBlocksWhenFull_andUnblocksAfterTake() throws Exception {
        MyBlockingQueue<String> queue = new MyBlockingQueueImpl<>(1);

        // Fill the queue
        queue.put("first");

        CountDownLatch putStarted = new CountDownLatch(1);
        CountDownLatch putFinished = new CountDownLatch(1);

        Thread producer = new Thread(() -> {
            putStarted.countDown();
            try {
                queue.put("second"); // should block until we take
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
            putFinished.countDown();
        });

        producer.start();

        // ensure producer has started and is likely blocked
        putStarted.await();
        Thread.sleep(100); // small delay to let it block

        // At this point, queue should still be size 1
        assertEquals(1, queue.getSize());

        // Now consume one item to free space
        String value = queue.take();
        assertEquals("first", value);

        // Now producer should be able to finish its put
        putFinished.await();
        assertEquals(1, queue.getSize()); // "second" is in
    }











}
