package ru.vsu.cs.oop.turbina_e.model;

import org.junit.jupiter.api.Test;

import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Тесты для проверки работы интервалов времени TimeSlot.
 */
class TimeSlotTest {

    @Test
    void overlaps_shouldReturnTrue_whenIntervalsOverlap() {
        TimeSlot slot1 = new TimeSlot(LocalTime.of(9, 0), LocalTime.of(10, 30));
        TimeSlot slot2 = new TimeSlot(LocalTime.of(10, 0), LocalTime.of(11, 0));

        assertTrue(slot1.overlaps(slot2), "Интервалы с частичным пересечением должны считаться пересекающимися");
        assertTrue(slot2.overlaps(slot1), "Пересечение должно быть симметричным");
    }

    @Test
    void overlaps_shouldReturnFalse_whenIntervalsDoNotOverlap() {
        TimeSlot slot1 = new TimeSlot(LocalTime.of(9, 0), LocalTime.of(10, 0));
        TimeSlot slot2 = new TimeSlot(LocalTime.of(10, 0), LocalTime.of(11, 0));

        assertFalse(slot1.overlaps(slot2), "Интервалы, идущие подряд, не должны считаться пересекающимися");
        assertFalse(slot2.overlaps(slot1));
    }

    @Test
    void constructor_shouldThrowException_whenEndNotAfterStart() {
        assertThrows(IllegalArgumentException.class,
                () -> new TimeSlot(LocalTime.of(10, 0), LocalTime.of(10, 0)),
                "Если время окончания не позже начала, должен быть брошен IllegalArgumentException");

        assertThrows(IllegalArgumentException.class,
                () -> new TimeSlot(LocalTime.of(11, 0), LocalTime.of(10, 0)));
    }
}
