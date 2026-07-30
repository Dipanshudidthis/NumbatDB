package storage;

import java.io.IOException;
import java.util.Objects;

class MiniDatabase implements AutoCloseable {
    private final DiskManager diskManager;
    private Header header;

    public MiniDatabase(DiskManager diskManager) throws IOException {
        this.diskManager = Objects.requireNonNull(diskManager, "diskManager must not be null");
        initialize();
    }

    private void initialize() throws IOException {
        if (diskManager.fileLength() == 0) {
            // File is empty, create default header
            this.header = new Header(0, 1);
            byte[] headerBytes = HeaderSerializer.serialize(header);
            diskManager.write(0, headerBytes);
        } else {
            // File has data, read existing header
            byte[] headerBytes = diskManager.read(0, HeaderSerializer.HEADER_SIZE);
            this.header = HeaderSerializer.deserialize(headerBytes);
        }
    }

    private long rowOffset(int index) {
        return HeaderSerializer.HEADER_SIZE + (long) index * RowSerializer.ROW_SIZE;
    }

    private void writeHeader() throws IOException {
        diskManager.write(0, HeaderSerializer.serialize(header));
    }

    private void checkIndex(int index) {
        if (index < 0 || index >= header.getNumberOfRows()) {
            throw new IndexOutOfBoundsException(
                    "Index " + index + " out of bounds for size " + header.getNumberOfRows());
        }
    }

    /**
     * Inserts a row, assigning it the next available id.
     * Returns the stored Row with its assigned id.
     */
    public Row insert(Row row) throws IOException {
        Objects.requireNonNull(row, "row must not be null");
        int assignedId = header.getNextRowId();
        Row stored = new Row(assignedId, row.getName(), row.getAge());
        int count = header.getNumberOfRows();
        diskManager.write(rowOffset(count), RowSerializer.serialize(stored));
        header = new Header(count + 1, assignedId + 1);
        writeHeader();
        return stored;
    }

    /**
     * Returns the row stored at the given 0-based slot index.
     */
    public Row getByIndex(int index) throws IOException {
        checkIndex(index);
        byte[] data = diskManager.read(rowOffset(index), RowSerializer.ROW_SIZE);
        return RowSerializer.deserialize(data);
    }

    /**
     * Overwrites the row at the given index, preserving its original id.
     */
    public void updateByIndex(int index, Row row) throws IOException {
        Objects.requireNonNull(row, "row must not be null");
        checkIndex(index);
        Row existing = getByIndex(index);
        Row updated = new Row(existing.getId(), row.getName(), row.getAge());
        diskManager.write(rowOffset(index), RowSerializer.serialize(updated));
    }

    /**
     * Deletes the row at the given index by shifting subsequent rows left by one slot.
     */
    public void deleteByIndex(int index) throws IOException {
        checkIndex(index);
        int count = header.getNumberOfRows();
        for (int i = index + 1; i < count; i++) {
            byte[] data = diskManager.read(rowOffset(i), RowSerializer.ROW_SIZE);
            diskManager.write(rowOffset(i - 1), data);
        }
        header = new Header(count - 1, header.getNextRowId());
        writeHeader();
    }

    public int size() {
        return header.getNumberOfRows();
    }

    @Override
    public void close() throws IOException {
        diskManager.close();
    }
}