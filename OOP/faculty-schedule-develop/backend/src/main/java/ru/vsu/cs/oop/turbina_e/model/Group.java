package ru.vsu.cs.oop.turbina_e.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Учебная группа, например «7-2» или «ПМИ-23-1».
 * <p>
 * Группа привязана к курсу и содержит список студентов.
 */
public class Group {

    /**
     * Название группы, например «7-2».
     */
    private final String name;

    /**
     * Номер курса, на котором учится группа (1, 2, 3, 4).
     */
    private final int course;

    /**
     * Список студентов, состоящих в этой группе.
     */
    private final List<Student> students = new ArrayList<>();

    /**
     * Создаёт новую учебную группу.
     *
     * @param name   название группы
     * @param course курс группы
     */
    public Group(String name, int course) {
        this.name = name;
        this.course = course;
    }

    /**
     * @return название группы
     */
    public String getName() {
        return name;
    }

    /**
     * @return номер курса группы
     */
    public int getCourse() {
        return course;
    }

    /**
     * @return список студентов группы (живой список)
     */
    public List<Student> getStudents() {
        return students;
    }

    /**
     * Добавляет студента в группу.
     *
     * @param student студент, которого нужно добавить
     */
    public void addStudent(Student student) {
        students.add(student);
    }

    @Override
    public String toString() {
        return "Group{" +
                "name='" + name + '\'' +
                ", course=" + course +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Group)) return false;
        Group group = (Group) o;
        return Objects.equals(name, group.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name);
    }
}
