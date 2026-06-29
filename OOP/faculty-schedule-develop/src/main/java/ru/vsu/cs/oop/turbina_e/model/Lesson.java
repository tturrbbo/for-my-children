package ru.vsu.cs.oop.turbina_e.model;

import java.time.DayOfWeek;

/**
 * Конкретное занятие в расписании.
 * <p>
 * Содержит:
 * <ul>
 *     <li>дисциплину ({@link Subject});</li>
 *     <li>группу студентов ({@link Group});</li>
 *     <li>преподавателя ({@link Teacher});</li>
 *     <li>аудиторию ({@link Classroom});</li>
 *     <li>день недели ({@link DayOfWeek});</li>
 *     <li>интервал времени пары ({@link TimeSlot});</li>
 *     <li>тип занятия ({@link LessonType});</li>
 *     <li>тип недели ({@link WeekType}).</li>
 * </ul>
 */
public class Lesson {

    private final Subject subject;
    private final Group group;
    private final Teacher teacher;
    private final Classroom classroom;
    private final DayOfWeek dayOfWeek;
    private final TimeSlot timeSlot;
    private final LessonType type;
    private final WeekType weekType;   // числитель / знаменатель / обе недели

    /**
     * Создаёт новое занятие.
     *
     * @param subject    дисциплина
     * @param group      группа студентов
     * @param teacher    преподаватель
     * @param classroom  аудитория
     * @param dayOfWeek  день недели
     * @param timeSlot   интервал времени пары
     * @param type       тип занятия (лекция, практика, лабораторная)
     * @param weekType   тип недели (числитель, знаменатель, обе)
     */
    public Lesson(Subject subject,
                  Group group,
                  Teacher teacher,
                  Classroom classroom,
                  DayOfWeek dayOfWeek,
                  TimeSlot timeSlot,
                  LessonType type,
                  WeekType weekType) {
        this.subject = subject;
        this.group = group;
        this.teacher = teacher;
        this.classroom = classroom;
        this.dayOfWeek = dayOfWeek;
        this.timeSlot = timeSlot;
        this.type = type;
        this.weekType = weekType;
    }

    /**
     * @return дисциплина занятия
     */
    public Subject getSubject() {
        return subject;
    }

    /**
     * @return группа студентов
     */
    public Group getGroup() {
        return group;
    }

    /**
     * @return преподаватель
     */
    public Teacher getTeacher() {
        return teacher;
    }

    /**
     * @return аудитория, в которой проходит занятие
     */
    public Classroom getClassroom() {
        return classroom;
    }

    /**
     * @return день недели занятия
     */
    public DayOfWeek getDayOfWeek() {
        return dayOfWeek;
    }

    /**
     * @return интервал времени занятия
     */
    public TimeSlot getTimeSlot() {
        return timeSlot;
    }

    /**
     * @return тип занятия (лекция, практика, лабораторная)
     */
    public LessonType getType() {
        return type;
    }

    /**
     * @return тип недели, к которой относится занятие
     */
    public WeekType getWeekType() {
        return weekType;
    }

    @Override
    public String toString() {
        return "Lesson{" +
                "subject=" + subject.getName() +
                ", type=" + type +
                ", weekType=" + weekType +
                ", group=" + group.getName() +
                ", teacher=" + teacher.getFullName() +
                ", classroom=" + classroom.getRoomNumber() +
                ", dayOfWeek=" + dayOfWeek +
                ", timeSlot=" + timeSlot +
                '}';
    }
}
