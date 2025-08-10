import java.io.IOException;
import java.time.Instant;
import java.util.Random;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;
import java.util.logging.Logger;

public class Worker implements Runnable {
    private static final Logger LOG = Logger.getLogger(Worker.class.getName());

    private final String name;
    private final SharedTaskQueue queue;
    private final ResultWriter results;
    private final Random rng = new Random();

    public Worker(String name, SharedTaskQueue queue, ResultWriter results) {
        this.name = name;
        this.queue = queue;
        this.results = results;
    }

    @Override
    public void run() {
        LOG.info(() -> name + " started.");
        try {
            while (true) {
                Task t = queue.take();

                if (t.poison) {
                    LOG.info(() -> name + " received poison pill; exiting.");
                    break;
                }

                try {
                    String line = process(t);
                    results.writeLine(line);
                    LOG.fine(() -> name + " processed task " + t.id);
                } catch (IOException io) {
                    LOG.log(Level.SEVERE, name + " I/O error for task " + t.id, io);
                } catch (RuntimeException ex) {
                    LOG.log(Level.SEVERE, name + " runtime error on task " + t.id, ex);
                }
            }
        } catch (InterruptedException ie) {
            Thread.currentThread().interrupt();
            LOG.log(Level.WARNING, name + " interrupted; terminating.", ie);
        } finally {
            LOG.info(() -> name + " completed.");
        }
    }

    private String process(Task t) {
        try {
            TimeUnit.MILLISECONDS.sleep(100 + rng.nextInt(400));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Interrupted during processing", e);
        }

        if (t.payload.contains("ERR")) {
            throw new RuntimeException("Simulated failure for payload: " + t.payload);
        }

        return String.format("%s | worker=%s | taskId=%d | payload=%s",
                Instant.now(), name, t.id, t.payload);
    }
}
