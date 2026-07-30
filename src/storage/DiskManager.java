package storage;

import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.file.Path;
import java.util.Objects;

public class DiskManager implements AutoCloseable {
    private final RandomAccessFile file;

    public DiskManager(Path filePath) throws IOException {
        Objects.requireNonNull(filePath, "filePath must not be null");
        this.file = new RandomAccessFile(filePath.toFile(), "rw");
    }

    public void write(long offset, byte[] data) throws IOException {
        Objects.requireNonNull(data, "data must not be null");
        if (offset < 0) {
            throw new IllegalArgumentException("offset must not be negative");
        }
        file.seek(offset);
        file.write(data);
    }

    public byte[] read(long offset, int length) throws IOException {
        if (offset < 0) {
            throw new IllegalArgumentException("offset must not be negative");
        }
        if (length <= 0) {
            throw new IllegalArgumentException("length must be positive");
        }
        if (offset + length > file.length()) {
            throw new IOException("Read beyond end of file: offset=" + offset + " length=" + length + " fileSize=" + file.length());
        }
        file.seek(offset);
        byte[] data = new byte[length];
        file.readFully(data);
        return data;
    }

    public long fileLength() throws IOException {
        return file.length();
    }

    @Override
    public void close() throws IOException {
        file.close();
    }
}
