package ru.vsu.cs.oop.turbina_e.model;

import java.util.Objects;

/**
 * Студент факультета.
 * <p>
 * У студента есть идентификатор, полное имя и ссылка на учебную группу.
 */
public class Student {

    /**
     * Уникальный идентификатор студента.
     */
    private final long id;

    /**
     * Полное имя студента (ФИО).
     */
    private final String fullName;

    /**
     * Группа, в которой учится студент.
     */
    private Group group;

    /**
     * Создаёт нового студента.
     *
     * @param id       идентификатор студента
     * @param fullName ФИО студента
     * @param group    учебная группа
     */
    public Student(long id, String fullName, Group group) {
        this.id = id;
        this.fullName = fullName;
        this.group = group;
    }

    /**
     * @return идентификатор студента
     */
    public long getId() {
        return id;
    }

    /**
     * @return полное имя студента (ФИО)
     */
    public String getFullName() {
        return fullName;
    }

    /**
     * @return группа, в которой учится студент
     */
    public Group getGroup() {
        return group;
    }

    /**
     * Изменяет группу у студента.
     *
     * @param group новая учебная группа
     */
    public void setGroup(Group group) {
        this.group = group;
    }

    @Override
    public String toString() {
        return "Student{" +
                "id=" + id +
                ", fullName='" + fullName + '\'' +
                ", group=" + (group != null ? group.getName() : null) +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Student)) return false;
        Student student = (Student) o;
        return id == student.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
