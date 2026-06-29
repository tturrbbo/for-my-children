import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

public class InteractiveCircleArcApp extends JFrame {
    private BufferedImage buffer;
    private JPanel canvas;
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

    private Point startPoint;
    private boolean isDrawing = false;
    private CircleArc circleArc;
    private List<Shape> savedShapes;

    private Color selectedStartColor = Color.BLACK;
    private Color selectedEndColor = Color.BLACK;

    private static class Shape {
        String type;
        int centerX, centerY, radius;
        double startAngle, endAngle;
        Color startColor, endColor;
        boolean invert, interpolate;

        Shape(String type, int centerX, int centerY, int radius, double startAngle, double endAngle,
              Color startColor, Color endColor, boolean invert, boolean interpolate) {
            this.type = type;
            this.centerX = centerX;
            this.centerY = centerY;
            this.radius = radius;
            this.startAngle = startAngle;
            this.endAngle = endAngle;
            this.startColor = startColor;
            this.endColor = endColor;
            this.invert = invert;
            this.interpolate = interpolate;
        }
    }

    public InteractiveCircleArcApp() {
        setTitle("Интерактивное рисование окружностей и дуг");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        int canvasWidth = screenSize.width - 200;
        int canvasHeight = screenSize.height - 100;

        buffer = new BufferedImage(canvasWidth, canvasHeight, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2d = buffer.createGraphics();
        g2d.setColor(Color.WHITE);
        g2d.fillRect(0, 0, buffer.getWidth(), buffer.getHeight());
        g2d.dispose();

        circleArc = new CircleArc();
        circleArc.buffer = this.buffer;

        savedShapes = new ArrayList<>();

        canvas = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                drawSavedShapes();
                if (isDrawing && startPoint != null) {
                    drawPreview(g);
                } else {
                    g.drawImage(buffer, 0, 0, null);
                }
            }
        };
        canvas.setPreferredSize(new Dimension(canvasWidth, canvasHeight));

        JPanel topControlPanel = new JPanel();
        topControlPanel.setLayout(new FlowLayout(FlowLayout.LEFT));
        topControlPanel.setPreferredSize(new Dimension(screenSize.width - 200, 100));

        String[] shapes = {"Окружность", "Дуга", "Пакмен"};
        shapeComboBox = new JComboBox<>(shapes);
        shapeComboBox.addActionListener(e -> updateInterpolationCheckbox());
        topControlPanel.add(new JLabel("Форма:"));
        topControlPanel.add(shapeComboBox);

        startColorButton = new JButton("Выбрать начальный цвет");
        startColorButton.addActionListener(e -> {
            Color newColor = JColorChooser.showDialog(this, "Выберите начальный цвет", selectedStartColor);
            if (newColor != null) {
                selectedStartColor = newColor;
            }
        });
        topControlPanel.add(new JLabel("Начальный цвет:"));
        topControlPanel.add(startColorButton);

        interpolateColorCheckBox = new JCheckBox("Применить интерполяцию");
        interpolateColorCheckBox.addActionListener(e -> {
            endColorButton.setEnabled(interpolateColorCheckBox.isSelected() && !shapeComboBox.getSelectedItem().equals("Окружность"));
        });
        topControlPanel.add(interpolateColorCheckBox);

        endColorButton = new JButton("Выбрать конечный цвет");
        endColorButton.setEnabled(false);
        endColorButton.addActionListener(e -> {
            Color newColor = JColorChooser.showDialog(this, "Выберите конечный цвет", selectedEndColor);
            if (newColor != null) {
                selectedEndColor = newColor;
            }
        });
        topControlPanel.add(new JLabel("Конечный цвет:"));
        topControlPanel.add(endColorButton);

        invertArcCheckBox = new JCheckBox("Инвертировать дугу");
        topControlPanel.add(invertArcCheckBox);

        undoButton = new JButton("Убрать последнее");
        undoButton.addActionListener(e -> {
            if (!savedShapes.isEmpty()) {
                savedShapes.remove(savedShapes.size() - 1);
                updateUndoButtonState();
                canvas.repaint();
            }
        });
        topControlPanel.add(undoButton);

        clearButton = new JButton("Очистить");
        clearButton.addActionListener(e -> clearCanvas());
        topControlPanel.add(clearButton);

        JPanel rightControlPanel = new JPanel();
        rightControlPanel.setLayout(new BoxLayout(rightControlPanel, BoxLayout.Y_AXIS));
        rightControlPanel.setPreferredSize(new Dimension(180, canvasHeight - 100));

        radiusField = new JTextField("100", 5);
        JPanel radiusPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        radiusPanel.add(new JLabel("Радиус:"));
        radiusPanel.add(radiusField);
        rightControlPanel.add(radiusPanel);

        startAngleField = new JTextField("0", 5);
        endAngleField = new JTextField("90", 5);
        JPanel anglePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        anglePanel.add(new JLabel("Начальный угол (градусы):"));
        anglePanel.add(startAngleField);
        anglePanel.add(Box.createVerticalStrut(10));
        anglePanel.add(new JLabel("Конечный угол (градусы):"));
        anglePanel.add(endAngleField);
        rightControlPanel.add(anglePanel);

        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                if (getExtendedState() == JFrame.NORMAL) {
                    Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
                    int reducedWidth = (int) (screenSize.width * 0.75);
                    int reducedHeight = (int) (screenSize.height * 0.75);
                    setSize(reducedWidth, reducedHeight);
                }
            }
        });

        canvas.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                startPoint = e.getPoint();
                isDrawing = true;
                canvas.repaint();
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                if (isDrawing) {
                    if (e.getButton() == MouseEvent.BUTTON3) {
                        saveShape();
                    }
                    drawShape(e.getButton() == MouseEvent.BUTTON1);
                    isDrawing = false;
                    startPoint = null;
                    updateUndoButtonState();
                    canvas.repaint();
                }
            }
        });

        canvas.addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                if (isDrawing) {
                    startPoint = e.getPoint();
                    canvas.repaint();
                }
            }
        });

        setLayout(new BorderLayout());
        add(topControlPanel, BorderLayout.NORTH);
        add(rightControlPanel, BorderLayout.EAST);
        add(canvas, BorderLayout.CENTER);

        updateInterpolationCheckbox();
        updateUndoButtonState();
    }

    private void updateInterpolationCheckbox() {
        boolean isCircle = shapeComboBox.getSelectedItem().equals("Окружность");
        interpolateColorCheckBox.setEnabled(!isCircle);
        if (isCircle) {
            interpolateColorCheckBox.setSelected(false);
            endColorButton.setEnabled(false);
        } else {
            endColorButton.setEnabled(interpolateColorCheckBox.isSelected());
        }

        invertArcCheckBox.setEnabled(!isCircle);
        if (isCircle) {
            invertArcCheckBox.setSelected(false);
        }
        startAngleField.setEnabled(!isCircle);
        endAngleField.setEnabled(!isCircle);
    }

    private void updateUndoButtonState() {
        undoButton.setEnabled(!savedShapes.isEmpty());
    }

    private void drawPreview(Graphics g) {
        if (startPoint == null) return;

        int radius = getRadiusFromInput();
        int centerX = startPoint.x;
        int centerY = startPoint.y;
        String shape = (String) shapeComboBox.getSelectedItem();
        boolean invert = invertArcCheckBox.isSelected();
        boolean interpolate = interpolateColorCheckBox.isSelected() && !shape.equals("Окружность");
        double startAngle = Math.toRadians(getAngleFromInput(startAngleField));
        double endAngle = Math.toRadians(getAngleFromInput(endAngleField));

        BufferedImage savedBuffer = new BufferedImage(buffer.getWidth(), buffer.getHeight(), BufferedImage.TYPE_INT_RGB);
        Graphics2D g2d = savedBuffer.createGraphics();
        g2d.drawImage(buffer, 0, 0, null);
        g2d.dispose();

        if (shape.equals("Окружность")) {
            circleArc.drawCircle(centerX, centerY, radius, selectedStartColor);
        } else if (shape.equals("Дуга")) {
            circleArc.drawArc(centerX, centerY, radius, startAngle, endAngle,
                    selectedStartColor, interpolate ? selectedEndColor : selectedStartColor, invert);
        } else if (shape.equals("Пакмен")) {
            circleArc.drawPacmanOutline(centerX, centerY, radius, startAngle, endAngle,
                    selectedStartColor, interpolate ? selectedEndColor : selectedStartColor);
        }

        g.drawImage(buffer, 0, 0, null);

        g2d = buffer.createGraphics();
        g2d.drawImage(savedBuffer, 0, 0, null);
        g2d.dispose();
    }

    private void drawSavedShapes() {
        Graphics2D g2d = buffer.createGraphics();
        g2d.setColor(Color.WHITE);
        g2d.fillRect(0, 0, buffer.getWidth(), buffer.getHeight());
        g2d.dispose();

        for (Shape shape : savedShapes) {
            if (shape.type.equals("Окружность")) {
                circleArc.drawCircle(shape.centerX, shape.centerY, shape.radius, shape.startColor);
            } else if (shape.type.equals("Дуга")) {
                circleArc.drawArc(shape.centerX, shape.centerY, shape.radius,
                        shape.startAngle, shape.endAngle,
                        shape.startColor, shape.interpolate ? shape.endColor : shape.startColor,
                        shape.invert);
            } else if (shape.type.equals("Пакмен")) {
                circleArc.drawPacmanOutline(shape.centerX, shape.centerY, shape.radius,
                        shape.startAngle, shape.endAngle,
                        shape.startColor, shape.interpolate ? shape.endColor : shape.startColor);
            }
        }
    }

    private void drawShape(boolean temporary) {
        int radius = getRadiusFromInput();
        int centerX = startPoint.x;
        int centerY = startPoint.y;
        String shape = (String) shapeComboBox.getSelectedItem();
        boolean invert = invertArcCheckBox.isSelected();
        boolean interpolate = interpolateColorCheckBox.isSelected() && !shape.equals("Окружность");
        double startAngle = Math.toRadians(getAngleFromInput(startAngleField));
        double endAngle = Math.toRadians(getAngleFromInput(endAngleField));

        drawSavedShapes();
        if (temporary) {
            if (shape.equals("Окружность")) {
                circleArc.drawCircle(centerX, centerY, radius, selectedStartColor);
            } else if (shape.equals("Дуга")) {
                circleArc.drawArc(centerX, centerY, radius, startAngle, endAngle,
                        selectedStartColor, interpolate ? selectedEndColor : selectedStartColor, invert);
            } else if (shape.equals("Пакмен")) {
                circleArc.drawPacmanOutline(centerX, centerY, radius, startAngle, endAngle,
                        selectedStartColor, interpolate ? selectedEndColor : selectedStartColor);
            }
        }

        circleArc.repaintCanvas();
    }

    private void saveShape() {
        int radius = getRadiusFromInput();
        int centerX = startPoint.x;
        int centerY = startPoint.y;
        String shape = (String) shapeComboBox.getSelectedItem();
        boolean invert = invertArcCheckBox.isSelected();
        boolean interpolate = interpolateColorCheckBox.isSelected() && !shape.equals("Окружность");
        double startAngle = Math.toRadians(getAngleFromInput(startAngleField));
        double endAngle = Math.toRadians(getAngleFromInput(endAngleField));

        savedShapes.add(new Shape(shape, centerX, centerY, radius, startAngle, endAngle,
                selectedStartColor, selectedEndColor, invert, interpolate));
    }

    private int getRadiusFromInput() {
        try {
            return Integer.parseInt(radiusField.getText());
        } catch (NumberFormatException e) {
            return 100;
        }
    }

    private double getAngleFromInput(JTextField field) {
        try {
            return Double.parseDouble(field.getText());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private Color getSelectedStartColor() {
        return selectedStartColor;
    }

    private Color getSelectedEndColor() {
        return selectedEndColor;
    }

    private void clearCanvas() {
        savedShapes.clear();
        Graphics2D g2d = buffer.createGraphics();
        g2d.setColor(Color.WHITE);
        g2d.fillRect(0, 0, buffer.getWidth(), buffer.getHeight());
        g2d.dispose();
        updateUndoButtonState();
        canvas.repaint();
    }
}