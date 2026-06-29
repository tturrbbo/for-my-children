package ru.vsu.cs.oop.turbina_e;

import ru.vsu.cs.oop.turbina_e.engine.ScheduleEngine;
import ru.vsu.cs.oop.turbina_e.model.*;

import java.time.DayOfWeek;
import java.time.LocalTime;

/**
 * Точка входа в приложение.
 * <p>
 * Демонстрирует работу движка расписания:
 * <ul>
 *     <li>создаёт тестовые данные (группу, преподавателя, предметы, аудиторию);</li>
 *     <li>добавляет занятия для числителя и знаменателя;</li>
 *     <li>выводит расписание группы на понедельник для числителя и знаменателя.</li>
 * </ul>
 */
public class Main {

    public static void main(String[] args) {
        ScheduleEngine engine = new ScheduleEngine();

        Group group = new Group("7-2", 2);
        Teacher teacher = new Teacher(1L, "Толстобров А. П.");
        Subject subjectJava = new Subject("CS101", "Программирование на Java");
        Subject subjectMath = new Subject("MATH101", "Математический анализ");
        Classroom classroom = new Classroom("А-301", 30);

        TimeSlot pair1 = new TimeSlot(LocalTime.of(9, 0), LocalTime.of(10, 30));

        // Занятие по Java: числитель
        Lesson javaNumerator = new Lesson(
                subjectJava,
                group,
                teacher,
                classroom,
                DayOfWeek.MONDAY,
                pair1,
                LessonType.LECTURE,
                WeekType.NUMERATOR
        );

        engine.addLesson(javaNumerator);

        // Занятие по матанализу: знаменатель, то же время — допускается
        Lesson mathDenominator = new Lesson(
                subjectMath,
                group,
                teacher,
                classroom,
                DayOfWeek.MONDAY,
                pair1,
                LessonType.PRACTICE,
                WeekType.DENOMINATOR
        );

        engine.addLesson(mathDenominator);

        System.out.println("Расписание группы " + group.getName() + " на понедельник, числитель:");
        engine.getLessonsForGroup(group, DayOfWeek.MONDAY, WeekType.NUMERATOR)
                .forEach(System.out::println);

        System.out.println();
        System.out.println("Расписание группы " + group.getName() + " на понедельник, знаменатель:");
        engine.getLessonsForGroup(group, DayOfWeek.MONDAY, WeekType.DENOMINATOR)
                .forEach(System.out::println);
    }
}
