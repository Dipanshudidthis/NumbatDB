package storage;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class MiniDatabaseTest {

    public static void main(String[] args) throws IOException {
        testInsertAndGetByIndex();
        testInsertAssignsIncrementingIds();
        testUpdateByIndex();
        testDeleteByIndexShiftsRows();
        testDeleteFirstRow();
        testDeleteLastRow();
        testGetByIndexOutOfBounds();
        testUpdateByIndexOutOfBounds();
        testDeleteByIndexOutOfBounds();
        testPersistenceAcrossReopens();

        System.out.println("All tests passed.");
    }

    // ── helpers ──────────────────────────────────────────────────────────────

    private static MiniDatabase openFresh() throws IOException {
        Path tmp = Files.createTempFile("numbat_test_", ".db");
        tmp.toFile().deleteOnExit();
        return new MiniDatabase(new DiskManager(tmp));
    }

    private static void assertEqual(Row expected, Row actual, String testName) {
        if (!expected.equals(actual)) {
            fail(testName, "Expected " + expected + " but got " + actual);
        }
    }

    private static void assertEqual(int expected, int actual, String testName) {
        if (expected != actual) {
            fail(testName, "Expected " + expected + " but got " + actual);
        }
    }

    private static void fail(String testName, String message) {
        throw new AssertionError("[FAIL] " + testName + ": " + message);
    }

    // ── tests ─────────────────────────────────────────────────────────────────

    private static void testInsertAndGetByIndex() throws IOException {
        try (MiniDatabase db = openFresh()) {
            Row inserted = db.insert(new Row(0, "Alice", 30));
            Row fetched = db.getByIndex(0);
            assertEqual(inserted, fetched, "testInsertAndGetByIndex");
            assertEqual(1, db.size(), "testInsertAndGetByIndex size");
        }
    }

    private static void testInsertAssignsIncrementingIds() throws IOException {
        try (MiniDatabase db = openFresh()) {
            Row a = db.insert(new Row(0, "Alice", 30));
            Row b = db.insert(new Row(0, "Bob", 25));
            Row c = db.insert(new Row(0, "Carol", 40));

            if (a.getId() == b.getId() || b.getId() == c.getId()) {
                fail("testInsertAssignsIncrementingIds", "Duplicate ids assigned");
            }
            assertEqual(3, db.size(), "testInsertAssignsIncrementingIds size");
        }
    }

    private static void testUpdateByIndex() throws IOException {
        try (MiniDatabase db = openFresh()) {
            Row inserted = db.insert(new Row(0, "Alice", 30));
            db.updateByIndex(0, new Row(0, "Alicia", 31));
            Row updated = db.getByIndex(0);

            if (!updated.getName().equals("Alicia") || updated.getAge() != 31) {
                fail("testUpdateByIndex", "Updated row has wrong values: " + updated);
            }
            // id must be preserved
            if (updated.getId() != inserted.getId()) {
                fail("testUpdateByIndex", "Id should be preserved after update");
            }
            assertEqual(1, db.size(), "testUpdateByIndex size");
        }
    }

    private static void testDeleteByIndexShiftsRows() throws IOException {
        try (MiniDatabase db = openFresh()) {
            db.insert(new Row(0, "Alice", 30));
            Row bob   = db.insert(new Row(0, "Bob",   25));
            Row carol = db.insert(new Row(0, "Carol", 40));

            db.deleteByIndex(0); // delete Alice

            assertEqual(2, db.size(), "testDeleteByIndexShiftsRows size");
            assertEqual(bob,   db.getByIndex(0), "testDeleteByIndexShiftsRows[0]");
            assertEqual(carol, db.getByIndex(1), "testDeleteByIndexShiftsRows[1]");
        }
    }

    private static void testDeleteFirstRow() throws IOException {
        try (MiniDatabase db = openFresh()) {
            db.insert(new Row(0, "A", 1));
            Row b = db.insert(new Row(0, "B", 2));
            db.deleteByIndex(0);
            assertEqual(1, db.size(), "testDeleteFirstRow size");
            assertEqual(b, db.getByIndex(0), "testDeleteFirstRow[0]");
        }
    }

    private static void testDeleteLastRow() throws IOException {
        try (MiniDatabase db = openFresh()) {
            Row a = db.insert(new Row(0, "A", 1));
            db.insert(new Row(0, "B", 2));
            db.deleteByIndex(1);
            assertEqual(1, db.size(), "testDeleteLastRow size");
            assertEqual(a, db.getByIndex(0), "testDeleteLastRow[0]");
        }
    }

    private static void testGetByIndexOutOfBounds() throws IOException {
        try (MiniDatabase db = openFresh()) {
            try {
                db.getByIndex(0);
                fail("testGetByIndexOutOfBounds", "Expected IndexOutOfBoundsException");
            } catch (IndexOutOfBoundsException e) {
                // expected
            }
        }
    }

    private static void testUpdateByIndexOutOfBounds() throws IOException {
        try (MiniDatabase db = openFresh()) {
            db.insert(new Row(0, "Alice", 30));
            try {
                db.updateByIndex(1, new Row(0, "Ghost", 0));
                fail("testUpdateByIndexOutOfBounds", "Expected IndexOutOfBoundsException");
            } catch (IndexOutOfBoundsException e) {
                // expected
            }
        }
    }

    private static void testDeleteByIndexOutOfBounds() throws IOException {
        try (MiniDatabase db = openFresh()) {
            try {
                db.deleteByIndex(0);
                fail("testDeleteByIndexOutOfBounds", "Expected IndexOutOfBoundsException");
            } catch (IndexOutOfBoundsException e) {
                // expected
            }
        }
    }

    private static void testPersistenceAcrossReopens() throws IOException {
        Path tmp = Files.createTempFile("numbat_persist_", ".db");
        tmp.toFile().deleteOnExit();

        Row inserted;
        try (MiniDatabase db = new MiniDatabase(new DiskManager(tmp))) {
            inserted = db.insert(new Row(0, "Persistent", 99));
        }

        try (MiniDatabase db = new MiniDatabase(new DiskManager(tmp))) {
            assertEqual(1, db.size(), "testPersistenceAcrossReopens size");
            assertEqual(inserted, db.getByIndex(0), "testPersistenceAcrossReopens[0]");
        }
    }
}
