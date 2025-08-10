import java.io.IOException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;
import java.util.logging.Logger;

public class DataProcessingSystem {
    private static final Logger LOG = Logger.getLogger(DataProcessingSystem.class.getName());

    public static void main(String[] args) {
        int numWorkers = args.length >= 1 ? parseInt(args[0], 4) : 4;
        int numTasks   = args.length >= 2 ? parseInt(args[1], 25) : 25;
        String outFile = args.length >= 3 ? args[2] : "results_java.txt";

        LOG.info(() -> String.format("Starting with workers=%d, tasks=%d, out=%s",
                numWorkers, numTasks, outFile));

        SharedTaskQueue queue = new SharedTaskQueue();

        try (ResultWriter writer = new ResultWriter(outFile)) {
            // Enqueue tasks
            List<Task> tasks = new ArrayList<>(numTasks);
            for (int i = 1; i <= numTasks; i++) {
                String payload = (i % 10 == 0) ? ("item-" + i + "-ERR") : ("item-" + i);
                tasks.add(new Task(i, payload));
            }
            tasks.forEach(queue::addTask);

            // Poison pills (one per worker)
            for (int i = 0; i < numWorkers; i++) queue.addTask(Task.poisonPill());

            ExecutorService pool = Executors.newFixedThreadPool(numWorkers);
            for (int i = 1; i <= numWorkers; i++) {
                pool.submit(new Worker("worker-" + i, queue, writer));
            }

            pool.shutdown();
            boolean finished = pool.awaitTermination(5, TimeUnit.MINUTES);
            if (!finished) {
                LOG.warning("Timeout waiting for workers; forcing shutdownNow().");
                pool.shutdownNow();
            }
        } catch (IOException io) {
            LOG.log(Level.SEVERE, "Failed to open result file: " + outFile, io);
        } catch (InterruptedException ie) {
            Thread.currentThread().interrupt();
            LOG.log(Level.SEVERE, "Main thread interrupted while awaiting termination.", ie);
        }

        LOG.info("All done at " + Instant.now() + ".");
    }

    private static int parseInt(String s, int def) {
        try { return Integer.parseInt(s); } catch (NumberFormatException e) { return def; }
    }
}
