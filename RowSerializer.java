import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.Objects;

class RowSerializer {
    private static final int NAME_SIZE = 256; // Fixed size for name in bytes
    private static final int TOTAL_SIZE = 264; // Total size of the serialized row

    public static byte[] serialize(Row row) {
        Objects.requireNonNull(row, "row must not be null");
        ByteBuffer buffer = ByteBuffer.allocate(TOTAL_SIZE);
        buffer.putInt(row.getId());
        
        byte[] nameBytes = row.getName().getBytes(StandardCharsets.UTF_8);
        if (nameBytes.length > NAME_SIZE) {
            throw new IllegalArgumentException("Name is too long to serialize");
        }
        buffer.put(nameBytes);
        buffer.position(4 + NAME_SIZE); // Move position to the end of the name field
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
        String name = new String(nameBytes, StandardCharsets.UTF_8).trim(); // Trim to remove padding
        
        int age = buffer.getInt();
        
        return new Row(id, name, age);
    }
}