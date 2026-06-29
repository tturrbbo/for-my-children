package ru.vsu.cs.oop.turbina_e.model;

import java.time.LocalTime;

/**
 * Интервал времени одной учебной пары.
 * <p>
 * Хранит время начала и окончания занятия и умеет проверять пересечение двух интервалов.
 */
public class TimeSlot {

    /**
     * Время начала пары.
     */
    private final LocalTime start;

    /**
     * Время окончания пары.
     */
    private final LocalTime end;

    /**
     * Создаёт интервал времени пары.
     *
     * @param start время начала
     * @param end   время окончания (должно быть позже начала)
     * @throws IllegalArgumentException если время окончания не позже времени начала
     */
    public TimeSlot(LocalTime start, LocalTime end) {
        if (end.isBefore(start) || end.equals(start)) {
            throw new IllegalArgumentException("Время окончания должно быть позже времени начала");
        }
        this.start = start;
        this.end = end;
    }

    /**
     * @return время начала пары
     */
    public LocalTime getStart() {
        return start;
    }

    /**
     * @return время окончания пары
     */
    public LocalTime getEnd() {
        return end;
    }

    /**
     * Проверяет пересечение двух интервалов времени.
     * <p>
     * Интервалы считаются пересекающимися, если:
     * <ul>
     *     <li>начало одного строго раньше конца другого, и</li>
     *     <li>начало другого строго раньше конца первого.</li>
     * </ul>
     * Интервалы, которые только касаются границами (10:00–11:00 и 11:00–12:00),
     * пересекающимися не считаются.
     *
     * @param other другой интервал времени
     * @return {@code true}, если интервалы пересекаются, иначе {@code false}
     */
    public boolean overlaps(TimeSlot other) {
        return this.start.isBefore(other.end) && other.start.isBefore(this.end);
    }

    @Override
    public String toString() {
        return start + "–" + end;
    }
}
