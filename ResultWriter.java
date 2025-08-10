import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.locks.ReentrantLock;

public class ResultWriter implements AutoCloseable {
    private final BufferedWriter bw;
    private final ReentrantLock lock = new ReentrantLock(true);

    public ResultWriter(String filePath) throws IOException {
        Path p = Path.of(filePath).toAbsolutePath();
        if (p.getParent() != null) Files.createDirectories(p.getParent());
        this.bw = new BufferedWriter(new FileWriter(p.toFile(), false));
    }

    public void writeLine(String line) throws IOException {
        lock.lock();
        try {
            bw.write(line);
            bw.newLine();
        } finally {
            lock.unlock();
        }
    }

    @Override
    public void close() throws IOException {
        lock.lock();
        try {
            bw.flush();
            bw.close();
        } finally {
            lock.unlock();
        }
    }
}
