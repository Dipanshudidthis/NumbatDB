package storage;

import java.util.Objects;

public final class Row {
    private final int id;
    private final String name;
    private final int age;

    public Row(int id, String name, int age) {
        Objects.requireNonNull(name, "name must not be null");
        this.id = id;
        this.name = name;
        this.age = age;
    }

    //getters
    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getAge() {
        return age;
    }

    @Override
    public String toString() {
        return "Row{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", age=" + age +
                '}';
    }

    //equals
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Row row = (Row) obj;
        return id == row.id && age == row.age && name.equals(row.name);
    }

    //hashCode
    @Override
    public int hashCode() {
        int result = id;
        result = 31 * result + name.hashCode();
        result = 31 * result + age;
        return result;
    }
}