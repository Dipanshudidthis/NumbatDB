package storage;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.Objects;

public class RowSerializer {
    private static final int NAME_SIZE = 256;
    private static final int TOTAL_SIZE = Integer.BYTES + NAME_SIZE + Integer.BYTES;

    public static byte[] serialize(Row row) {
        Objects.requireNonNull(row, "row must not be null");
        ByteBuffer buffer = ByteBuffer.allocate(TOTAL_SIZE);
        buffer.putInt(row.getId());

        byte[] nameBytes = row.getName().getBytes(StandardCharsets.UTF_8);
        if (nameBytes.length > NAME_SIZE) {
            throw new IllegalArgumentException("Name is too long to serialize");
        }
        buffer.put(nameBytes);
        for (int i = nameBytes.length; i < NAME_SIZE; i++) {
            buffer.put((byte) 0);
        }
        buffer.putInt(row.getAge());

        return buffer.array();
    }

    public static Row deserialize(byte[] data) {
        Objects.requireNonNull(data, "data must not be null");
        if (data.length != TOTAL_SIZE) {
            throw new IllegalArgumentException("Invalid data length for deserialization");
        }

        ByteBuffer buffer = ByteBuffer.wrap(data);
        int id = buffer.getInt();

        byte[] nameBytes = new byte[NAME_SIZE];
        buffer.get(nameBytes);
        int nameLength = 0;
        while (nameLength < nameBytes.length && nameBytes[nameLength] != 0) {
            nameLength++;
        }
        String name = new String(nameBytes, 0, nameLength, StandardCharsets.UTF_8);

        int age = buffer.getInt();

        return new Row(id, name, age);
    }
}