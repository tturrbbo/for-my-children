package ru.vsu.cs.oop.turbina_e.engine;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.vsu.cs.oop.turbina_e.model.*;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Тесты для проверки логики движка расписания ScheduleEngine.
 */
class ScheduleEngineTest {

    private ScheduleEngine engine;

    private Group group1;
    private Group group2;
    private Teacher teacher1;
    private Teacher teacher2;
    private Subject subjectJava;
    private Subject subjectMath;
    private Classroom classroomA;
    private TimeSlot slotFirstPair;

    @BeforeEach
    void setUp() {
        engine = new ScheduleEngine();

        group1 = new Group("7-2", 2);
        group2 = new Group("7-1", 2);

        teacher1 = new Teacher(1L, "Толстобров А. П.");
        teacher2 = new Teacher(2L, "Иванов И. И.");

        subjectJava = new Subject("CS101", "Программирование на Java");
        subjectMath = new Subject("MATH101", "Математический анализ");

        classroomA = new Classroom("А-301", 30);
        slotFirstPair = new TimeSlot(LocalTime.of(9, 0), LocalTime.of(10, 30));
    }

    @Test
    void addLesson_shouldAddLesson_whenNoConflicts() {
        Lesson lesson = new Lesson(
                subjectJava,
                group1,
                teacher1,
                classroomA,
                DayOfWeek.MONDAY,
                slotFirstPair,
                LessonType.LECTURE,
                WeekType.NUMERATOR
        );

        engine.addLesson(lesson);

        List<Lesson> allLessons = engine.getAllLessons();
        assertEquals(1, allLessons.size(), "После добавления одного занятия размер списка должен быть 1");
        assertEquals(lesson, allLessons.get(0), "Добавленное занятие должно присутствовать в списке");
    }

    @Test
    void addLesson_shouldThrowException_whenGroupConflictSameTimeSameWeek() {
        Lesson first = new Lesson(
                subjectJava,
                group1,
                teacher1,
                classroomA,
                DayOfWeek.MONDAY,
                slotFirstPair,
                LessonType.LECTURE,
                WeekType.NUMERATOR
        );
        engine.addLesson(first);

        Lesson conflicting = new Lesson(
                subjectMath,
                group1,
                teacher2,
                classroomA,
                DayOfWeek.MONDAY,
                slotFirstPair,
                LessonType.PRACTICE,
                WeekType.NUMERATOR
        );

        assertThrows(IllegalArgumentException.class,
                () -> engine.addLesson(conflicting),
                "Для одной и той же группы в один день, время и неделю должен быть конфликт");
    }

    @Test
    void addLesson_shouldThrowException_whenTeacherConflictSameTimeSameWeek() {
        Lesson first = new Lesson(
                subjectJava,
                group1,
                teacher1,
                classroomA,
                DayOfWeek.MONDAY,
                slotFirstPair,
                LessonType.LECTURE,
                WeekType.NUMERATOR
        );
        engine.addLesson(first);

        Lesson conflicting = new Lesson(
                subjectMath,
                group2,
                teacher1,
                new Classroom("Б-201", 40),
                DayOfWeek.MONDAY,
                slotFirstPair,
                LessonType.PRACTICE,
                WeekType.NUMERATOR
        );

        assertThrows(IllegalArgumentException.class,
                () -> engine.addLesson(conflicting),
                "Один и тот же преподаватель не может вести две пары в одно и то же время");
    }

    @Test
    void addLesson_shouldThrowException_whenClassroomConflictSameTimeSameWeek() {
        Lesson first = new Lesson(
                subjectJava,
                group1,
                teacher1,
                classroomA,
                DayOfWeek.MONDAY,
                slotFirstPair,
                LessonType.LECTURE,
                WeekType.NUMERATOR
        );
        engine.addLesson(first);

        Lesson conflicting = new Lesson(
                subjectMath,
                group2,
                teacher2,
                classroomA,
                DayOfWeek.MONDAY,
                slotFirstPair,
                LessonType.PRACTICE,
                WeekType.NUMERATOR
        );

        assertThrows(IllegalArgumentException.class,
                () -> engine.addLesson(conflicting),
                "В одной аудитории не могут проходить два занятия в одно и то же время");
    }

    @Test
    void addLesson_shouldNotConflict_whenNumeratorVsDenominator() {
        Lesson numerator = new Lesson(
                subjectJava,
                group1,
                teacher1,
                classroomA,
                DayOfWeek.MONDAY,
                slotFirstPair,
                LessonType.LECTURE,
                WeekType.NUMERATOR
        );
        engine.addLesson(numerator);

        Lesson denominator = new Lesson(
                subjectMath,
                group1,
                teacher1,
                classroomA,
                DayOfWeek.MONDAY,
                slotFirstPair,
                LessonType.PRACTICE,
                WeekType.DENOMINATOR
        );

        assertDoesNotThrow(() -> engine.addLesson(denominator),
                "Числитель и знаменатель не должны конфликтовать между собой");
        assertEquals(2, engine.getAllLessons().size());
    }

    @Test
    void getLessonsForGroupByWeekType_shouldReturnCorrectLessons() {
        Lesson javaNumerator = new Lesson(
                subjectJava,
                group1,
                teacher1,
                classroomA,
                DayOfWeek.MONDAY,
                slotFirstPair,
                LessonType.LECTURE,
                WeekType.NUMERATOR
        );
        Lesson mathDenominator = new Lesson(
                subjectMath,
                group1,
                teacher1,
                classroomA,
                DayOfWeek.MONDAY,
                slotFirstPair,
                LessonType.PRACTICE,
                WeekType.DENOMINATOR
        );
        Lesson englishBoth = new Lesson(
                new Subject("ENG101", "Английский язык"),
                group1,
                teacher2,
                new Classroom("А-302", 25),
                DayOfWeek.MONDAY,
                new TimeSlot(LocalTime.of(10, 40), LocalTime.of(12, 10)),
                LessonType.PRACTICE,
                WeekType.BOTH
        );

        engine.addLesson(javaNumerator);
        engine.addLesson(mathDenominator);
        engine.addLesson(englishBoth);

        List<Lesson> numeratorLessons = engine.getLessonsForGroup(group1, DayOfWeek.MONDAY, WeekType.NUMERATOR);
        List<Lesson> denominatorLessons = engine.getLessonsForGroup(group1, DayOfWeek.MONDAY, WeekType.DENOMINATOR);

        assertEquals(2, numeratorLessons.size(), "Для числителя должно быть 2 занятия (NUMERATOR + BOTH)");
        assertTrue(numeratorLessons.contains(javaNumerator));
        assertTrue(numeratorLessons.contains(englishBoth));

        assertEquals(2, denominatorLessons.size(), "Для знаменателя должно быть 2 занятия (DENOMINATOR + BOTH)");
        assertTrue(denominatorLessons.contains(mathDenominator));
        assertTrue(denominatorLessons.contains(englishBoth));
    }

    @Test
    void removeLesson_shouldRemoveLesson_whenLessonExists() {
        Lesson lesson = new Lesson(
                subjectJava,
                group1,
                teacher1,
                classroomA,
                DayOfWeek.MONDAY,
                slotFirstPair,
                LessonType.LECTURE,
                WeekType.NUMERATOR
        );

        engine.addLesson(lesson);
        assertEquals(1, engine.getAllLessons().size());

        boolean removed = engine.removeLesson(lesson);
        assertTrue(removed, "Удаление существующего занятия должно вернуть true");
        assertEquals(0, engine.getAllLessons().size(), "После удаления список должен быть пустым");
    }

    @Test
    void removeLesson_shouldReturnFalse_whenLessonDoesNotExist() {
        Lesson lesson = new Lesson(
                subjectJava,
                group1,
                teacher1,
                classroomA,
                DayOfWeek.MONDAY,
                slotFirstPair,
                LessonType.LECTURE,
                WeekType.NUMERATOR
        );

        boolean removed = engine.removeLesson(lesson);
        assertFalse(removed, "Удаление несуществующего занятия должно вернуть false");
        assertEquals(0, engine.getAllLessons().size());
    }

    @Test
    void removeLesson_shouldNotAffectOtherLessons() {
        Lesson lesson1 = new Lesson(
                subjectJava,
                group1,
                teacher1,
                classroomA,
                DayOfWeek.MONDAY,
                slotFirstPair,
                LessonType.LECTURE,
                WeekType.NUMERATOR
        );
        Lesson lesson2 = new Lesson(
                subjectMath,
                group1,
                teacher2,
                classroomA,
                DayOfWeek.TUESDAY,
                slotFirstPair,
                LessonType.PRACTICE,
                WeekType.NUMERATOR
        );

        engine.addLesson(lesson1);
        engine.addLesson(lesson2);
        assertEquals(2, engine.getAllLessons().size());

        engine.removeLesson(lesson1);
        assertEquals(1, engine.getAllLessons().size());
        assertTrue(engine.getAllLessons().contains(lesson2));
        assertFalse(engine.getAllLessons().contains(lesson1));
    }
}
