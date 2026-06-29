package ui;

import javax.swing.*;

import shapes.Arc;
import shapes.Circle;
import shapes.Drawable;
import shapes.Pacman;

import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;

public class CircleDrawingApp extends JFrame {

    private CanvasPanel canvas;
    private JComboBox<String> shapeComboBox;
    private JButton startColorButton;
    private JButton endColorButton;
    private JCheckBox invertArcCheckBox;
    private JCheckBox interpolateColorCheckBox;
    private JTextField radiusField;
    private JTextField startAngleField;
    private JTextField endAngleField;
    private JButton clearButton;
    private JButton undoButton;

    private Point mousePos = null;
    private Drawable previewShape = null;

    private Color selectedStartColor = Color.BLACK;
    private Color selectedEndColor = Color.BLACK;

    public CircleDrawingApp() {
        setTitle("Интерактивное рисование: Круг, Дуга, Пакмен (Брезенхем)");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setExtendedState(JFrame.MAXIMIZED_BOTH);

        canvas = new CanvasPanel();
        canvas.setBackground(Color.WHITE);

        setupControlPanel();
        setupMouseListeners();

        add(canvas, BorderLayout.CENTER);

        updateControlStates();
    }

    private void setupControlPanel() {
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        topPanel.add(new JLabel("Фигура:"));
        String[] shapes = {"Окружность", "Дуга", "Пакмен"};
        shapeComboBox = new JComboBox<>(shapes);
        shapeComboBox.addActionListener(e -> updateControlStates());
        topPanel.add(shapeComboBox);

        startColorButton = new JButton("Начальный цвет");
        startColorButton.addActionListener(e -> {
            Color c = JColorChooser.showDialog(this, "Начальный цвет", selectedStartColor);
            if (c != null) selectedStartColor = c;
        });
        topPanel.add(new JLabel("  Нач. цвет:"));
        topPanel.add(startColorButton);

        interpolateColorCheckBox = new JCheckBox("Градиент");
        interpolateColorCheckBox.addActionListener(e -> updateControlStates());
        topPanel.add(interpolateColorCheckBox);

        endColorButton = new JButton("Конечный цвет");
        endColorButton.addActionListener(e -> {
            Color c = JColorChooser.showDialog(this, "Конечный цвет", selectedEndColor);
            if (c != null) selectedEndColor = c;
        });
        topPanel.add(new JLabel("  Кон. цвет:"));
        topPanel.add(endColorButton);

        invertArcCheckBox = new JCheckBox("Инвертировать дугу");
        topPanel.add(invertArcCheckBox);

        topPanel.add(Box.createHorizontalStrut(30));

        radiusField = new JTextField("100", 5);
        topPanel.add(new JLabel("Радиус:"));
        topPanel.add(radiusField);

        startAngleField = new JTextField("0", 5);
        endAngleField = new JTextField("90", 5);
        topPanel.add(new JLabel("  Угол от:"));
        topPanel.add(startAngleField);
        topPanel.add(new JLabel("до:"));
        topPanel.add(endAngleField);
        topPanel.add(new JLabel("°"));

        undoButton = new JButton("Undo");
        undoButton.addActionListener(e -> canvas.undoLast());
        topPanel.add(undoButton);

        clearButton = new JButton("Очистить");
        clearButton.addActionListener(e -> canvas.clear());
        topPanel.add(clearButton);

        add(topPanel, BorderLayout.NORTH);
    }

    private void setupMouseListeners() {
        canvas.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                if (e.getButton() == MouseEvent.BUTTON1) {
                    addShapeAt(e.getPoint());
                }
            }
        });

        canvas.addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                mousePos = e.getPoint();
                updatePreview();
            }
        });
    }

    private void addShapeAt(Point p) {
        int radius = parseInt(radiusField.getText(), 100);
        String type = (String) shapeComboBox.getSelectedItem();
        double startAngle = Math.toRadians(parseDouble(startAngleField.getText(), 0));
        double endAngle = Math.toRadians(parseDouble(endAngleField.getText(), 90));
        boolean interpolate = interpolateColorCheckBox.isSelected() && !"Окружность".equals(type);
        boolean invert = invertArcCheckBox.isSelected();

        Color c1 = selectedStartColor;
        Color c2 = interpolate ? selectedEndColor : selectedStartColor;

        Drawable shape = null;

        if ("Окружность".equals(type)) {
            shape = new Circle(p.x, p.y, radius, c1);
        } else if ("Дуга".equals(type)) {
            shape = new Arc(p.x, p.y, radius, startAngle, endAngle, c1, c2, invert);
        } else if ("Пакмен".equals(type)) {
            shape = new Pacman(p.x, p.y, radius, startAngle, endAngle, c1, c2);
        }

        if (shape != null) {
            canvas.addShape(shape);
        }
    }

    private void updatePreviewShape() {
        if (mousePos == null) {
            previewShape = null;
            return;
        }

        int radius = parseInt(radiusField.getText(), 100);
        String type = (String) shapeComboBox.getSelectedItem();
        double startAngle = Math.toRadians(parseDouble(startAngleField.getText(), 0));
        double endAngle = Math.toRadians(parseDouble(endAngleField.getText(), 90));
        boolean interpolate = interpolateColorCheckBox.isSelected() && !"Окружность".equals(type);
        boolean invert = invertArcCheckBox.isSelected();

        Color c1 = selectedStartColor;
        Color c2 = interpolate ? selectedEndColor : selectedStartColor;

        if ("Окружность".equals(type)) {
            previewShape = new Circle(mousePos.x, mousePos.y, radius, new Color(c1.getRed(), c1.getGreen(), c1.getBlue(), 100));
        } else if ("Дуга".equals(type)) {
            previewShape = new Arc(mousePos.x, mousePos.y, radius, startAngle, endAngle, 
                                   new Color(c1.getRed(), c1.getGreen(), c1.getBlue(), 100),
                                   new Color(c2.getRed(), c2.getGreen(), c2.getBlue(), 100), invert);
        } else if ("Пакмен".equals(type)) {
            previewShape = new Pacman(mousePos.x, mousePos.y, radius, startAngle, endAngle,
                                      new Color(c1.getRed(), c1.getGreen(), c1.getBlue(), 100),
                                      new Color(c2.getRed(), c2.getGreen(), c2.getBlue(), 100));
        }
        canvas.setPreviewShape(previewShape);
        
    }

    private void updatePreview() {
        updatePreviewShape();
        canvas.repaint();
    }

    private void updateControlStates() {
        boolean isCircle = "Окружность".equals(shapeComboBox.getSelectedItem());
        interpolateColorCheckBox.setEnabled(!isCircle);
        endColorButton.setEnabled(interpolateColorCheckBox.isSelected() && !isCircle);
        invertArcCheckBox.setEnabled(!isCircle);
        startAngleField.setEnabled(!isCircle);
        endAngleField.setEnabled(!isCircle);

        if (isCircle) {
            interpolateColorCheckBox.setSelected(false);
            invertArcCheckBox.setSelected(false);
        }

        updatePreview();
    }

    private int parseInt(String text, int def) {
        try { return Integer.parseInt(text); } catch (Exception e) { return def; }
    }

    private double parseDouble(String text, double def) {
        try { return Double.parseDouble(text); } catch (Exception e) { return def; }
    }
}