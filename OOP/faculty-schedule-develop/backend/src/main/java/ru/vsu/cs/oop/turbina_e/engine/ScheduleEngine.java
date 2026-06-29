package ru.vsu.cs.oop.turbina_e.engine;

import ru.vsu.cs.oop.turbina_e.model.Classroom;
import ru.vsu.cs.oop.turbina_e.model.Group;
import ru.vsu.cs.oop.turbina_e.model.Lesson;
import ru.vsu.cs.oop.turbina_e.model.Teacher;
import ru.vsu.cs.oop.turbina_e.model.WeekType;

import java.time.DayOfWeek;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Движок расписания факультета.
 * <p>
 * Отвечает за:
 * <ul>
 *     <li>хранение всех занятий ({@link Lesson}) в памяти;</li>
 *     <li>проверку конфликтов при добавлении новых занятий;</li>
 *     <li>получение расписания для группы, преподавателя и аудитории.</li>
 * </ul>
 * Расписание хранится только в оперативной памяти и не привязано к БД или файлам.
 */
public class ScheduleEngine {

    /**
     * Список всех занятий, добавленных в расписание.
     */
    private final List<Lesson> lessons = new ArrayList<>();

    /**
     * Добавляет новое занятие в расписание.
     * <p>
     * Перед добавлением выполняется проверка на конфликты:
     * занятие не будет добавлено, если в это же время и в тот же день
     * уже существует занятие:
     * <ul>
     *     <li>у той же группы;</li>
     *     <li>у того же преподавателя;</li>
     *     <li>в той же аудитории;</li>
     * </ul>
     * при условии, что тип недели пересекается (числитель/знаменатель/обе недели).
     *
     * @param newLesson занятие, которое нужно добавить
     * @throws IllegalArgumentException если найден конфликт в расписании
     */
    public void addLesson(Lesson newLesson) {
        validateNoConflicts(newLesson);
        lessons.add(newLesson);
    }

    /**
     * Проверяет, что новое занятие не конфликтует с уже существующими.
     * <p>
     * Конфликты возможны:
     * <ul>
     *     <li>по группе (две пары одной группе в одно и то же время);</li>
     *     <li>по преподавателю;</li>
     *     <li>по аудитории.</li>
     * </ul>
     * Учитываются:
     * <ul>
     *     <li>день недели;</li>
     *     <li>интервал времени пары;</li>
     *     <li>тип недели (числитель, знаменатель или обе недели).</li>
     * </ul>
     *
     * @param newLesson занятие, которое планируется добавить
     * @throws IllegalArgumentException если найден конфликт
     */
    private void validateNoConflicts(Lesson newLesson) {
        for (Lesson existing : lessons) {
            // Интересуют только занятия в один и тот же день
            if (!existing.getDayOfWeek().equals(newLesson.getDayOfWeek())) {
                continue;
            }

            // Если недели не пересекаются (числитель vs знаменатель) — конфликта нет
            if (!weeksIntersect(existing.getWeekType(), newLesson.getWeekType())) {
                continue;
            }

            // Если нет пересечения по времени — конфликта нет
            if (!existing.getTimeSlot().overlaps(newLesson.getTimeSlot())) {
                continue;
            }

            // 1. Конфликт по группе
            if (existing.getGroup().equals(newLesson.getGroup())) {
                throw new IllegalArgumentException(
                        "Конфликт расписания: у группы " + newLesson.getGroup().getName() +
                                " уже есть занятие в это время: " + existing
                );
            }

            // 2. Конфликт по преподавателю
            if (existing.getTeacher().equals(newLesson.getTeacher())) {
                throw new IllegalArgumentException(
                        "Конфликт расписания: у преподавателя " + newLesson.getTeacher().getFullName() +
                                " уже есть занятие в это время: " + existing
                );
            }

            // 3. Конфликт по аудитории
            if (existing.getClassroom().equals(newLesson.getClassroom())) {
                throw new IllegalArgumentException(
                        "Конфликт расписания: аудитория " + newLesson.getClassroom().getRoomNumber() +
                                " занята другим занятием: " + existing
                );
            }
        }
    }

    /**
     * Проверяет, пересекаются ли типы недели у двух занятий.
     * <p>
     * Логика:
     * <ul>
     *     <li>числитель и знаменатель не пересекаются;</li>
     *     <li>если хотя бы один тип — {@link WeekType#BOTH}, пересечение есть;</li>
     *     <li>одинаковые типы недель пересекаются.</li>
     * </ul>
     *
     * @param w1 тип недели первого занятия
     * @param w2 тип недели второго занятия
     * @return {@code true}, если занятия могут пересекаться по неделе, иначе {@code false}
     */
    private boolean weeksIntersect(WeekType w1, WeekType w2) {
        if (w1 == WeekType.BOTH || w2 == WeekType.BOTH) {
            return true;
        }
        return w1 == w2;
    }

    /**
     * Возвращает все занятия указанной группы в заданный день недели.
     * Тип недели при этом не учитывается.
     *
     * @param group    учебная группа
     * @param dayOfWeek день недели
     * @return список занятий группы в этот день, отсортированный по времени начала
     */
    public List<Lesson> getLessonsForGroup(Group group, DayOfWeek dayOfWeek) {
        return lessons.stream()
                .filter(l -> l.getGroup().equals(group) && l.getDayOfWeek().equals(dayOfWeek))
                .sorted(Comparator.comparing(l -> l.getTimeSlot().getStart()))
                .collect(Collectors.toList());
    }

    /**
     * Возвращает занятия группы в конкретный день и для конкретного типа недели.
     * <p>
     * Занятия с типом недели {@link WeekType#BOTH} (обе недели) попадают в расписание всегда.
     *
     * @param group    учебная группа
     * @param dayOfWeek день недели
     * @param weekType тип недели (числитель или знаменатель)
     * @return список занятий группы в заданный день и неделю, отсортированный по времени начала
     */
    public List<Lesson> getLessonsForGroup(Group group, DayOfWeek dayOfWeek, WeekType weekType) {
        return lessons.stream()
                .filter(l -> l.getGroup().equals(group))
                .filter(l -> l.getDayOfWeek().equals(dayOfWeek))
                .filter(l -> l.getWeekType() == WeekType.BOTH || l.getWeekType() == weekType)
                .sorted(Comparator.comparing(l -> l.getTimeSlot().getStart()))
                .collect(Collectors.toList());
    }

    /**
     * Возвращает занятия конкретного преподавателя в указанный день недели.
     *
     * @param teacher  преподаватель
     * @param dayOfWeek день недели
     * @return список занятий преподавателя в этот день, отсортированный по времени начала
     */
    public List<Lesson> getLessonsForTeacher(Teacher teacher, DayOfWeek dayOfWeek) {
        return lessons.stream()
                .filter(l -> l.getTeacher().equals(teacher) && l.getDayOfWeek().equals(dayOfWeek))
                .sorted(Comparator.comparing(l -> l.getTimeSlot().getStart()))
                .collect(Collectors.toList());
    }

    /**
     * Возвращает занятия, проходящие в указанной аудитории в заданный день недели.
     *
     * @param classroom аудитория
     * @param dayOfWeek день недели
     * @return список занятий в этой аудитории в указанный день,
     * отсортированный по времени начала
     */
    public List<Lesson> getLessonsForClassroom(Classroom classroom, DayOfWeek dayOfWeek) {
        return lessons.stream()
                .filter(l -> l.getClassroom().equals(classroom) && l.getDayOfWeek().equals(dayOfWeek))
                .sorted(Comparator.comparing(l -> l.getTimeSlot().getStart()))
                .collect(Collectors.toList());
    }

    /**
     * Возвращает копию списка всех занятий в расписании.
     *
     * @return новый список со всеми занятиями
     */
    public List<Lesson> getAllLessons() {
        return new ArrayList<>(lessons);
    }

    /**
     * Удаляет занятие из расписания.
     *
     * @param lesson занятие, которое нужно удалить
     * @return {@code true}, если занятие было найдено и удалено, иначе {@code false}
     */
    public boolean removeLesson(Lesson lesson) {
        return lessons.remove(lesson);
    }
}
