import java.util.Optional;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

public class SharedTaskQueue {
    private final BlockingQueue<Task> q = new LinkedBlockingQueue<>();

    public void addTask(Task t) {
        q.add(t);
    }

    /** Blocks until a task is available. */
    public Task take() throws InterruptedException {
        return q.take();
    }

    /** Timed poll (optional usage). */
    public Optional<Task> poll(long timeout, TimeUnit unit) throws InterruptedException {
        return Optional.ofNullable(q.poll(timeout, unit));
    }
}
