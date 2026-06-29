package ru.vsu.cs.oop.turbina_e.model;

import java.util.Objects;

/**
 * Аудитория (кабинет), в которой проводятся занятия.
 * <p>
 * Содержит номер аудитории и её вместимость (количество мест).
 */
public class Classroom {

    /**
     * Номер аудитории, например "А-301".
     */
    private final String roomNumber;

    /**
     * Максимальное количество студентов, которое может разместиться в аудитории.
     */
    private final int capacity;

    /**
     * Создаёт новую аудиторию.
     *
     * @param roomNumber номер аудитории
     * @param capacity   вместимость аудитории
     */
    public Classroom(String roomNumber, int capacity) {
        this.roomNumber = roomNumber;
        this.capacity = capacity;
    }

    /**
     * @return номер аудитории (кабинета)
     */
    public String getRoomNumber() {
        return roomNumber;
    }

    /**
     * @return вместимость аудитории (количество мест)
     */
    public int getCapacity() {
        return capacity;
    }

    @Override
    public String toString() {
        return "Classroom{" +
                "roomNumber='" + roomNumber + '\'' +
                ", capacity=" + capacity +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Classroom)) return false;
        Classroom that = (Classroom) o;
        return Objects.equals(roomNumber, that.roomNumber);
    }

    @Override
    public int hashCode() {
        return Objects.hash(roomNumber);
    }
}
