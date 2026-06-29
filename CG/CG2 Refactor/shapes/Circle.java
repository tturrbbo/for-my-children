package shapes;

import java.awt.Color;
import java.awt.Graphics2D;

import core.Bresenham;

public class Circle implements Drawable {
    private int centerX, centerY, radius;
    private Color color;

    public Circle(int centerX, int centerY, int radius, Color color) {
        this.centerX = centerX;
        this.centerY = centerY;
        this.radius = radius;
        this.color = color;
    }

    @Override
    public void draw(Graphics2D g) {
        Bresenham.drawCircle(g, centerX, centerY, radius, color);
    }
}
