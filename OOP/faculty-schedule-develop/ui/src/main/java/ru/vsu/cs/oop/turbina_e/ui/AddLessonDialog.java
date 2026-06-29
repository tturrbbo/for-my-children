package ru.vsu.cs.oop.turbina_e.ui;

import ru.vsu.cs.oop.turbina_e.engine.ScheduleEngine;
import ru.vsu.cs.oop.turbina_e.model.*;

import javax.swing.*;
import java.awt.*;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Map;

/**
 * Диалоговое окно для добавления нового занятия в расписание.
 */
public class AddLessonDialog extends JDialog {
    
    private final ScheduleEngine engine;
    private boolean success = false;
    
    private JTextField subjectNameField;
    private JTextField timeStartField;
    private JTextField timeEndField;
    private JTextField classroomField;
    private JTextField teacherField;
    private JTextField groupField;
    private JComboBox<DayOfWeek> dayComboBox;
    private JComboBox<WeekType> weekTypeComboBox;
    
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");
    
    public AddLessonDialog(JFrame parent, ScheduleEngine engine) {
        super(parent, "Добавить пару", true);
        this.engine = engine;
        initializeUI();
    }
    
    private void initializeUI() {
        setSize(600, 500);
        setLocationRelativeTo(getParent());
        
        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        Font fieldFont = new Font("Arial", Font.PLAIN, 14);
        
        int row = 0;
        
        addLabel(mainPanel, "Название пары:", gbc, 0, row);
        subjectNameField = new JTextField();
        subjectNameField.setFont(fieldFont);
        subjectNameField.setPreferredSize(new Dimension(300, 30));
        addComponent(mainPanel, subjectNameField, gbc, 1, row++);
        
        addLabel(mainPanel, "День недели:", gbc, 0, row);
        dayComboBox = new JComboBox<>(DayOfWeek.values());
        dayComboBox.setRenderer(new DayOfWeekRenderer());
        dayComboBox.setFont(fieldFont);
        dayComboBox.setPreferredSize(new Dimension(300, 30));
        addComponent(mainPanel, dayComboBox, gbc, 1, row++);
        
        addLabel(mainPanel, "Неделя:", gbc, 0, row);
        weekTypeComboBox = new JComboBox<>(WeekType.values());
        weekTypeComboBox.setRenderer(new WeekTypeRenderer());
        weekTypeComboBox.setFont(fieldFont);
        weekTypeComboBox.setPreferredSize(new Dimension(300, 30));
        addComponent(mainPanel, weekTypeComboBox, gbc, 1, row++);
        
        addLabel(mainPanel, "Время начала (HH:MM):", gbc, 0, row);
        timeStartField = new JTextField();
        timeStartField.setFont(fieldFont);
        timeStartField.setPreferredSize(new Dimension(300, 30));
        timeStartField.setToolTipText("Формат: HH:MM (например, 09:00)");
        addComponent(mainPanel, timeStartField, gbc, 1, row++);
        
        addLabel(mainPanel, "Время окончания (HH:MM):", gbc, 0, row);
        timeEndField = new JTextField();
        timeEndField.setFont(fieldFont);
        timeEndField.setPreferredSize(new Dimension(300, 30));
        timeEndField.setToolTipText("Формат: HH:MM (например, 10:30)");
        addComponent(mainPanel, timeEndField, gbc, 1, row++);
        
        addLabel(mainPanel, "Аудитория:", gbc, 0, row);
        classroomField = new JTextField();
        classroomField.setFont(fieldFont);
        classroomField.setPreferredSize(new Dimension(300, 30));
        addComponent(mainPanel, classroomField, gbc, 1, row++);
        
        addLabel(mainPanel, "ФИО преподавателя:", gbc, 0, row);
        teacherField = new JTextField();
        teacherField.setFont(fieldFont);
        teacherField.setPreferredSize(new Dimension(300, 30));
        addComponent(mainPanel, teacherField, gbc, 1, row++);
        
        addLabel(mainPanel, "Номер группы:", gbc, 0, row);
        groupField = new JTextField();
        groupField.setFont(fieldFont);
        groupField.setPreferredSize(new Dimension(300, 30));
        addComponent(mainPanel, groupField, gbc, 1, row++);
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(15, 0, 0, 0));
        
        JButton addButton = new JButton("Добавить");
        addButton.setFont(new Font("Arial", Font.BOLD, 14));
        addButton.setPreferredSize(new Dimension(120, 35));
        addButton.addActionListener(e -> addLesson());
        buttonPanel.add(addButton);
        
        JButton cancelButton = new JButton("Отмена");
        cancelButton.setFont(new Font("Arial", Font.PLAIN, 14));
        cancelButton.setPreferredSize(new Dimension(120, 35));
        cancelButton.addActionListener(e -> dispose());
        buttonPanel.add(cancelButton);
        
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.EAST;
        mainPanel.add(buttonPanel, gbc);
        
        add(mainPanel);
    }
    
    private void addLabel(JPanel panel, String text, GridBagConstraints gbc, int x, int y) {
        gbc.gridx = x;
        gbc.gridy = y;
        JLabel label = new JLabel(text);
        label.setFont(new Font("Arial", Font.PLAIN, 14));
        panel.add(label, gbc);
    }
    
    private void addComponent(JPanel panel, JComponent component, GridBagConstraints gbc, int x, int y) {
        gbc.gridx = x;
        gbc.gridy = y;
        panel.add(component, gbc);
    }
    
    private void addLesson() {
        try {
            if (subjectNameField.getText().trim().isEmpty() ||
                classroomField.getText().trim().isEmpty() ||
                teacherField.getText().trim().isEmpty() ||
                groupField.getText().trim().isEmpty() ||
                timeStartField.getText().trim().isEmpty() ||
                timeEndField.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, 
                        "Заполните все поля", 
                        "Ошибка", 
                        JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            DayOfWeek day = (DayOfWeek) dayComboBox.getSelectedItem();
            WeekType weekType = (WeekType) weekTypeComboBox.getSelectedItem();
            
            LocalTime start;
            LocalTime end;
            try {
                start = LocalTime.parse(timeStartField.getText().trim(), TIME_FORMATTER);
                end = LocalTime.parse(timeEndField.getText().trim(), TIME_FORMATTER);
            } catch (DateTimeParseException e) {
                JOptionPane.showMessageDialog(this, 
                        "Неверный формат времени. Используйте формат HH:MM (например, 09:00)", 
                        "Ошибка", 
                        JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            TimeSlot timeSlot = new TimeSlot(start, end);
            
            Subject subject = new Subject("", subjectNameField.getText().trim());
            Group group = new Group(groupField.getText().trim(), 1);
            Teacher teacher = new Teacher(System.currentTimeMillis(), teacherField.getText().trim());
            Classroom classroom = new Classroom(classroomField.getText().trim(), 30);
            
            Lesson lesson = new Lesson(
                    subject, group, teacher, classroom,
                    day, timeSlot, LessonType.LECTURE, weekType
            );
            
            engine.addLesson(lesson);
            
            success = true;
            JOptionPane.showMessageDialog(this, 
                    "Пара успешно добавлена!", 
                    "Успех", 
                    JOptionPane.INFORMATION_MESSAGE);
            dispose();
            
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, 
                    "Ошибка: " + e.getMessage(), 
                    "Ошибка", 
                    JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, 
                    "Неожиданная ошибка: " + e.getMessage(), 
                    "Ошибка", 
                    JOptionPane.ERROR_MESSAGE);
        }
    }
    
    public boolean isSuccess() {
        return success;
    }
    
    /**
     * Рендерер для отображения дней недели на русском языке.
     */
    private static class DayOfWeekRenderer extends DefaultListCellRenderer {
        private static final Map<DayOfWeek, String> DAY_NAMES_MAP = Map.of(
                DayOfWeek.MONDAY, "Понедельник",
                DayOfWeek.TUESDAY, "Вторник",
                DayOfWeek.WEDNESDAY, "Среда",
                DayOfWeek.THURSDAY, "Четверг",
                DayOfWeek.FRIDAY, "Пятница",
                DayOfWeek.SATURDAY, "Суббота",
                DayOfWeek.SUNDAY, "Воскресенье"
        );
        
        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                      boolean isSelected, boolean cellHasFocus) {
            super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
            if (value instanceof DayOfWeek) {
                setText(DAY_NAMES_MAP.get((DayOfWeek) value));
            }
            return this;
        }
    }
    
    /**
     * Рендерер для отображения типа недели на русском языке.
     */
    private static class WeekTypeRenderer extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                      boolean isSelected, boolean cellHasFocus) {
            super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
            if (value == WeekType.NUMERATOR) {
                setText("Числитель");
            } else if (value == WeekType.DENOMINATOR) {
                setText("Знаменатель");
            } else if (value == WeekType.BOTH) {
                setText("Обе недели");
            }
            return this;
        }
    }
}
