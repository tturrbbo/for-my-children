package ru.vsu.cs.oop.turbina_e.ui;

import javax.swing.*;

/**
 * Главный класс приложения с графическим интерфейсом на Swing.
 * Точка входа в программу.
 */
public class ScheduleApplication {
    
    public static void main(String[] args) {
        // Устанавливаем системный Look and Feel
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        // Запускаем GUI в Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {
            new ScheduleFrame().setVisible(true);
        });
    }
}
