package storage;

import java.nio.ByteBuffer;
import java.util.Objects;

public class HeaderSerializer {
    public static final int HEADER_SIZE = Integer.BYTES + Integer.BYTES;

    public static byte[] serialize(Header header) {
        Objects.requireNonNull(header, "header must not be null");
        ByteBuffer buffer = ByteBuffer.allocate(HEADER_SIZE);
        buffer.putInt(header.getNumberOfRows());
        buffer.putInt(header.getNextRowId());
        return buffer.array();
    }

    public static Header deserialize(byte[] data) {
        Objects.requireNonNull(data, "data must not be null");
        if (data.length != HEADER_SIZE) {
            throw new IllegalArgumentException("Invalid data length: expected " + HEADER_SIZE + " but got " + data.length);
        }
        ByteBuffer buffer = ByteBuffer.wrap(data);
        int numberOfRows = buffer.getInt();
        int nextRowId = buffer.getInt();
        return new Header(numberOfRows, nextRowId);
    }
}
