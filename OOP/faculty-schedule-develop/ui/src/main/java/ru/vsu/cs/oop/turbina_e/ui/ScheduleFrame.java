package ru.vsu.cs.oop.turbina_e.ui;

import ru.vsu.cs.oop.turbina_e.engine.ScheduleEngine;
import ru.vsu.cs.oop.turbina_e.model.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Главное окно приложения для отображения расписания.
 */
public class ScheduleFrame extends JFrame {
    
    private final ScheduleEngine engine;
    private JTable scheduleTable;
    private DefaultTableModel tableModel;
    private JComboBox<String> weekTypeComboBox;
    private List<Lesson> displayedLessons;
    
    private static final Map<DayOfWeek, String> DAY_NAMES = Map.of(
            DayOfWeek.MONDAY, "Понедельник",
            DayOfWeek.TUESDAY, "Вторник",
            DayOfWeek.WEDNESDAY, "Среда",
            DayOfWeek.THURSDAY, "Четверг",
            DayOfWeek.FRIDAY, "Пятница",
            DayOfWeek.SATURDAY, "Суббота",
            DayOfWeek.SUNDAY, "Воскресенье"
    );
    
    public ScheduleFrame() {
        engine = new ScheduleEngine();
        displayedLessons = new ArrayList<>();
        initializeTestData();
        initializeUI();
    }
    
    private void initializeTestData() {
        Group group1 = new Group("7-2", 2);
        Group group2 = new Group("8-1", 3);
        
        Teacher teacher1 = new Teacher(1L, "Толстобров А. П.");
        Teacher teacher2 = new Teacher(2L, "Иванов И. И.");
        Teacher teacher3 = new Teacher(3L, "Петрова М. С.");
        
        Subject java = new Subject("CS101", "Программирование на Java");
        Subject math = new Subject("MATH101", "Математический анализ");
        Subject physics = new Subject("PHYS201", "Физика");
        Subject english = new Subject("ENG101", "Английский язык");
        
        Classroom room1 = new Classroom("А-301", 30);
        Classroom room2 = new Classroom("Б-205", 25);
        Classroom room3 = new Classroom("В-101", 40);
        
        engine.addLesson(new Lesson(java, group1, teacher1, room1, 
                DayOfWeek.MONDAY, new TimeSlot(LocalTime.of(9, 0), LocalTime.of(10, 30)), 
                LessonType.LECTURE, WeekType.NUMERATOR));
        
        engine.addLesson(new Lesson(math, group1, teacher2, room2, 
                DayOfWeek.MONDAY, new TimeSlot(LocalTime.of(10, 45), LocalTime.of(12, 15)), 
                LessonType.PRACTICE, WeekType.NUMERATOR));
        
        engine.addLesson(new Lesson(physics, group1, teacher3, room3, 
                DayOfWeek.MONDAY, new TimeSlot(LocalTime.of(9, 0), LocalTime.of(10, 30)), 
                LessonType.LECTURE, WeekType.DENOMINATOR));
        
        engine.addLesson(new Lesson(english, group1, teacher2, room1, 
                DayOfWeek.TUESDAY, new TimeSlot(LocalTime.of(9, 0), LocalTime.of(10, 30)), 
                LessonType.PRACTICE, WeekType.BOTH));
        
        engine.addLesson(new Lesson(java, group2, teacher1, room2, 
                DayOfWeek.TUESDAY, new TimeSlot(LocalTime.of(10, 45), LocalTime.of(12, 15)), 
                LessonType.LECTURE, WeekType.BOTH));
        
        engine.addLesson(new Lesson(math, group1, teacher2, room1, 
                DayOfWeek.WEDNESDAY, new TimeSlot(LocalTime.of(9, 0), LocalTime.of(10, 30)), 
                LessonType.LECTURE, WeekType.NUMERATOR));
        
        engine.addLesson(new Lesson(physics, group1, teacher3, room3, 
                DayOfWeek.THURSDAY, new TimeSlot(LocalTime.of(13, 0), LocalTime.of(14, 30)), 
                LessonType.PRACTICE, WeekType.DENOMINATOR));
    }
    
    private void initializeUI() {
        setTitle("Расписание факультета");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 700);
        setLocationRelativeTo(null);
        
        JPanel topPanel = createTopPanel();
        createScheduleTable();
        
        setLayout(new BorderLayout());
        add(topPanel, BorderLayout.NORTH);
        add(new JScrollPane(scheduleTable), BorderLayout.CENTER);
        
        refreshSchedule();
    }
    
    private JPanel createTopPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panel.setBackground(Color.WHITE);
        
        JPanel weekPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        weekPanel.setBackground(Color.WHITE);
        
        JLabel label = new JLabel("Неделя:");
        weekTypeComboBox = new JComboBox<>(new String[]{"Числитель", "Знаменатель"});
        weekTypeComboBox.setSelectedItem("Числитель");
        weekTypeComboBox.addActionListener(e -> refreshSchedule());
        
        weekPanel.add(label);
        weekPanel.add(weekTypeComboBox);
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setBackground(Color.WHITE);
        
        JButton addButton = new JButton("Добавить пару");
        addButton.addActionListener(e -> showAddLessonDialog());
        buttonPanel.add(addButton);
        
        JButton deleteButton = new JButton("Удалить пару");
        deleteButton.addActionListener(e -> deleteSelectedLesson());
        buttonPanel.add(deleteButton);
        
        panel.add(weekPanel, BorderLayout.WEST);
        panel.add(buttonPanel, BorderLayout.EAST);
        
        return panel;
    }
    
    private void createScheduleTable() {
        String[] columnNames = {
                "День недели", "Название пары", "Время начала", "Время конца", "Аудитория", 
                "ФИО преподавателя", "Номер группы"
        };
        
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        scheduleTable = new JTable(tableModel) {
            @Override
            public Component prepareRenderer(javax.swing.table.TableCellRenderer renderer, int row, int column) {
                Component c = super.prepareRenderer(renderer, row, column);
                if (row < displayedLessons.size() && displayedLessons.get(row) == null) {
                    c.setBackground(new Color(240, 240, 240));
                    c.setForeground(new Color(200, 200, 200));
                } else {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : new Color(245, 245, 245));
                    c.setForeground(Color.BLACK);
                }
                return c;
            }
        };
        scheduleTable.setRowHeight(30);
        scheduleTable.setFont(new Font("Arial", Font.PLAIN, 14));
        scheduleTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 14));
        scheduleTable.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        scheduleTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        scheduleTable.setShowGrid(true);
        
        scheduleTable.getColumnModel().getColumn(0).setPreferredWidth(150);
        scheduleTable.getColumnModel().getColumn(1).setPreferredWidth(250);
        scheduleTable.getColumnModel().getColumn(2).setPreferredWidth(120);
        scheduleTable.getColumnModel().getColumn(3).setPreferredWidth(120);
        scheduleTable.getColumnModel().getColumn(4).setPreferredWidth(100);
        scheduleTable.getColumnModel().getColumn(5).setPreferredWidth(250);
        scheduleTable.getColumnModel().getColumn(6).setPreferredWidth(120);
    }
    
    private void refreshSchedule() {
        tableModel.setRowCount(0);
        displayedLessons.clear();
        
        String selectedWeekTypeStr = (String) weekTypeComboBox.getSelectedItem();
        if (selectedWeekTypeStr == null) {
            return;
        }
        
        WeekType selectedWeekType = "Числитель".equals(selectedWeekTypeStr) 
                ? WeekType.NUMERATOR 
                : WeekType.DENOMINATOR;
        
        List<Lesson> allLessons = engine.getAllLessons();
        
        Map<DayOfWeek, List<Lesson>> lessonsByDay = allLessons.stream()
                .filter(l -> l.getWeekType() == WeekType.BOTH || l.getWeekType() == selectedWeekType)
                .collect(Collectors.groupingBy(Lesson::getDayOfWeek));
        
        DayOfWeek[] daysOrder = {
                DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY,
                DayOfWeek.THURSDAY, DayOfWeek.FRIDAY, DayOfWeek.SATURDAY, DayOfWeek.SUNDAY
        };
        
        DayOfWeek previousDay = null;
        for (DayOfWeek day : daysOrder) {
            List<Lesson> dayLessons = lessonsByDay.get(day);
            if (dayLessons != null && !dayLessons.isEmpty()) {
                if (previousDay != null) {
                    addSeparatorRow();
                }
                
                dayLessons.sort((l1, l2) -> l1.getTimeSlot().getStart().compareTo(l2.getTimeSlot().getStart()));
                
                for (Lesson lesson : dayLessons) {
                    String dayName = DAY_NAMES.get(lesson.getDayOfWeek());
                    String subjectName = lesson.getSubject().getName();
                    String startTime = lesson.getTimeSlot().getStart().toString();
                    String endTime = lesson.getTimeSlot().getEnd().toString();
                    String classroom = lesson.getClassroom().getRoomNumber();
                    String teacher = lesson.getTeacher().getFullName();
                    String group = lesson.getGroup().getName();
                    
                    tableModel.addRow(new Object[]{
                            dayName, subjectName, startTime, endTime, classroom, teacher, group
                    });
                    displayedLessons.add(lesson);
                }
                
                previousDay = day;
            }
        }
    }
    
    private void addSeparatorRow() {
        tableModel.addRow(new Object[]{"─────", "─────", "─────", "─────", "─────", "─────", "─────"});
        displayedLessons.add(null);
    }
    
    private void showAddLessonDialog() {
        AddLessonDialog dialog = new AddLessonDialog(this, engine);
        dialog.setVisible(true);
        refreshSchedule();
    }
    
    private void deleteSelectedLesson() {
        int selectedRow = scheduleTable.getSelectedRow();
        if (selectedRow < 0 || selectedRow >= displayedLessons.size()) {
            JOptionPane.showMessageDialog(this, 
                    "Выберите пару для удаления", 
                    "Предупреждение", 
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        Lesson lessonToDelete = displayedLessons.get(selectedRow);
        if (lessonToDelete == null) {
            return;
        }
        
        int result = JOptionPane.showConfirmDialog(
                this,
                "Вы уверены, что хотите удалить выбранную пару?",
                "Подтверждение удаления",
                JOptionPane.YES_NO_OPTION
        );
        
        if (result == JOptionPane.YES_OPTION) {
            boolean removed = engine.removeLesson(lessonToDelete);
            if (removed) {
                JOptionPane.showMessageDialog(this, 
                        "Пара успешно удалена", 
                        "Успех", 
                        JOptionPane.INFORMATION_MESSAGE);
                refreshSchedule();
            } else {
                JOptionPane.showMessageDialog(this, 
                        "Ошибка при удалении пары", 
                        "Ошибка", 
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
