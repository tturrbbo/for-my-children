package shapes;

import java.awt.Color;
import java.awt.Graphics2D;

import core.Bresenham;

public class Arc implements Drawable {
    private int centerX, centerY, radius;
    private double startAngle, endAngle;
    private Color startColor, endColor;
    private boolean inverted;

    public Arc(int centerX, int centerY, int radius,
               double startAngle, double endAngle,
               Color startColor, Color endColor, boolean inverted) {
        this.centerX = centerX;
        this.centerY = centerY;
        this.radius = radius;
        this.startAngle = startAngle;
        this.endAngle = endAngle;
        this.startColor = startColor;
        this.endColor = endColor;
        this.inverted = inverted;
    }

    @Override
    public void draw(Graphics2D g) {
        Color colorFrom = inverted ? endColor : startColor;
        Color colorTo = inverted ? startColor : endColor;
        Bresenham.drawArc(g, centerX, centerY, radius, startAngle, endAngle, colorFrom, colorTo, inverted);
    }
}
