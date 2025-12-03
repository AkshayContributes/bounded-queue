import org.example.service.MyThreadPool;
import org.example.service.MyThreadPoolImpl;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class MyThreadPoolTest {

    private static final Logger logger = Logger.getLogger("test");
    @Test
    public void tasksAreExecutedByWorkers() throws InterruptedException {
        MyThreadPool pool = new MyThreadPoolImpl(4, 10);
        List<Integer> results = Collections.synchronizedList(new ArrayList<>());
        int taskCount = 20;

        for(int i = 0; i< taskCount; i++) {
            final int taskId     = i;
            pool.submit(() ->{
                String threadName = Thread.currentThread().getName();

                logger.info(String.format(
                        "Task %d STARTED by %s", taskId, threadName
                ));

                try {
                    Thread.sleep(10);
                } catch (InterruptedException ignored) {}

                logger.info(String.format(
                        "Task %d FINISHED by %s", taskId, threadName
                ));

                results.add(taskId);
            });
        }

        Thread.sleep(500);
        assertEquals(taskCount, results.size());
        pool.shutDown();
    }
}
