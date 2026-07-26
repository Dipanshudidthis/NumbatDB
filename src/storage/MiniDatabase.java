package storage;

import java.io.IOException;
import java.util.Objects;

class MiniDatabase {
    private final DiskManager diskManager;
    private Header header;

    public MiniDatabase(DiskManager diskManager) throws IOException {
        Objects.requireNonNull(diskManager, "diskManager must not be null");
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

    // Other methods for inserting, deleting, updating rows would go here
}