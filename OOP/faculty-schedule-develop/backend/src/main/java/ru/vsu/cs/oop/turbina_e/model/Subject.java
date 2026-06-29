package ru.vsu.cs.oop.turbina_e.model;

import java.util.Objects;

/**
 * Учебная дисциплина (предмет).
 * <p>
 * Описывается кодом предмета и его названием.
 */
public class Subject {

    /**
     * Код дисциплины, например "CS101".
     */
    private final String code;

    /**
     * Название дисциплины, например "Программирование на Java".
     */
    private final String name;

    /**
     * Создаёт новую дисциплину.
     *
     * @param code код дисциплины
     * @param name название дисциплины
     */
    public Subject(String code, String name) {
        this.code = code;
        this.name = name;
    }

    /**
     * @return код дисциплины
     */
    public String getCode() {
        return code;
    }

    /**
     * @return название дисциплины
     */
    public String getName() {
        return name;
    }

    @Override
    public String toString() {
        return "Subject{" +
                "code='" + code + '\'' +
                ", name='" + name + '\'' +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Subject)) return false;
        Subject subject = (Subject) o;
        return Objects.equals(code, subject.code);
    }

    @Override
    public int hashCode() {
        return Objects.hash(code);
    }
}
