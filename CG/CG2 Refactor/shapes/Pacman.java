package shapes;

import java.awt.Color;
import java.awt.Graphics2D;

import core.Bresenham;

public class Pacman implements Drawable {
    private int centerX, centerY, radius;
    private double mouthStartAngle, mouthEndAngle;
    private Color startColor, endColor;

    public Pacman(int centerX, int centerY, int radius,
                  double mouthStartAngle, double mouthEndAngle,
                  Color startColor, Color endColor) {
        this.centerX = centerX;
        this.centerY = centerY;
        this.radius = radius;
        this.mouthStartAngle = mouthStartAngle;
        this.mouthEndAngle = mouthEndAngle;
        this.startColor = startColor;
        this.endColor = endColor;
    }

    @Override
    public void draw(Graphics2D g) {
        // Дуга
        new Arc(centerX, centerY, radius, mouthStartAngle, mouthEndAngle, startColor, endColor, false).draw(g);

        // Линии к центру
        int x1 = centerX + (int) Math.round(radius * Math.cos(mouthStartAngle));
        int y1 = centerY - (int) Math.round(radius * Math.sin(mouthStartAngle));
        int x2 = centerX + (int) Math.round(radius * Math.cos(mouthEndAngle));
        int y2 = centerY - (int) Math.round(radius * Math.sin(mouthEndAngle));

        Bresenham.drawLine(g, centerX, centerY, x1, y1, startColor);
        Bresenham.drawLine(g, centerX, centerY, x2, y2, endColor);
    }
}