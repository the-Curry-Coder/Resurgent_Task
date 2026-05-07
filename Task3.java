import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

public class Task3 {

    public static class BankStatementBatchProcessor {

        // FIX: int++ is read-modify-write, not atomic. With 10 threads
        // hitting it concurrently we lose updates -> final count comes out
        // lower than actual. Switched to AtomicInteger so increment is atomic.
        private final AtomicInteger processedCount = new AtomicInteger(0);

        public void process(List<StatementRecord> records) throws InterruptedException {
            ExecutorService executor = Executors.newFixedThreadPool(10);

            for (StatementRecord record : records) {
                executor.submit(() -> {
                    processRecord(record);
                    processedCount.incrementAndGet();   // FIX: was processedCount++
                });
            }
            executor.shutdown();
            executor.awaitTermination(5, TimeUnit.MINUTES);
        }

        public int getProcessedCount() {
            return processedCount.get();
        }

        private void processRecord(StatementRecord record) {
            // unchanged
        }
    }

    static class StatementRecord { }
}
