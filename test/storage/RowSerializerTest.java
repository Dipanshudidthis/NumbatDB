package storage;

import java.nio.charset.StandardCharsets;

public class RowSerializerTest {

    public static void main(String[] args) {
        testSimpleRoundTrip();
        testExactly256Bytes();
        testExceeds256Bytes();
        testMultibyteUtf8();
        testEmptyName();

        System.out.println("All tests passed.");
    }

    private static void testSimpleRoundTrip() {
        Row original = new Row(1, "Alice", 30);
        byte[] data = RowSerializer.serialize(original);
        Row deserialized = RowSerializer.deserialize(data);
        assertEqual(original, deserialized, "testSimpleRoundTrip");
    }

    private static void testExactly256Bytes() {
        String name = "a".repeat(256);
        Row original = new Row(2, name, 25);
        byte[] data = RowSerializer.serialize(original);
        Row deserialized = RowSerializer.deserialize(data);
        assertEqual(original, deserialized, "testExactly256Bytes");
    }

    private static void testExceeds256Bytes() {
        String name = "a".repeat(257);
        try {
            RowSerializer.serialize(new Row(3, name, 40));
            fail("testExceeds256Bytes", "Expected IllegalArgumentException but none was thrown");
        } catch (IllegalArgumentException e) {
            // Expected
        }
    }

    private static void testMultibyteUtf8() {
        String[] names = {"José", "नाम", "😊", "café", "日本語"};
        for (String name : names) {
            byte[] utf8Bytes = name.getBytes(StandardCharsets.UTF_8);
            if (utf8Bytes.length > 256) {
                continue; // skip if name exceeds storage
            }
            Row original = new Row(4, name, 50);
            byte[] data = RowSerializer.serialize(original);
            Row deserialized = RowSerializer.deserialize(data);
            assertEqual(original, deserialized, "testMultibyteUtf8: \"" + name + "\"");
        }
    }

    private static void testEmptyName() {
        Row original = new Row(5, "", 99);
        byte[] data = RowSerializer.serialize(original);
        Row deserialized = RowSerializer.deserialize(data);
        assertEqual(original, deserialized, "testEmptyName");
    }

    private static void assertEqual(Row expected, Row actual, String testName) {
        if (!expected.equals(actual)) {
            fail(testName, "Expected " + expected + " but got " + actual);
        }
    }

    private static void fail(String testName, String message) {
        throw new AssertionError("[FAIL] " + testName + ": " + message);
    }
}
