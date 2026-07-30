package storage;

public final class Header {
    private final int numberOfRows;
    private final int nextRowId;

    public Header(int numberOfRows, int nextRowId) {
        if (numberOfRows < 0) {
            throw new IllegalArgumentException("numberOfRows must not be negative");
        }
        if (nextRowId < 0) {
            throw new IllegalArgumentException("nextRowId must not be negative");
        }
        this.numberOfRows = numberOfRows;
        this.nextRowId = nextRowId;
    }

    public int getNumberOfRows() {
        return numberOfRows;
    }

    public int getNextRowId() {
        return nextRowId;
    }
}