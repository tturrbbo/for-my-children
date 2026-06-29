package ru.vsu.cs.oop.turbina_e.model;

import java.util.Objects;

/**
 * Преподаватель факультета.
 * <p>
 * Содержит идентификатор и полное имя (ФИО).
 */
public class Teacher {

    /**
     * Уникальный идентификатор преподавателя.
     */
    private final long id;

    /**
     * Полное имя преподавателя (ФИО).
     */
    private final String fullName;

    /**
     * Создаёт нового преподавателя.
     *
     * @param id       идентификатор преподавателя
     * @param fullName ФИО преподавателя
     */
    public Teacher(long id, String fullName) {
        this.id = id;
        this.fullName = fullName;
    }

    /**
     * @return идентификатор преподавателя
     */
    public long getId() {
        return id;
    }

    /**
     * @return полное имя преподавателя (ФИО)
     */
    public String getFullName() {
        return fullName;
    }

    @Override
    public String toString() {
        return "Teacher{" +
                "id=" + id +
                ", fullName='" + fullName + '\'' +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Teacher)) return false;
        Teacher teacher = (Teacher) o;
        return id == teacher.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
