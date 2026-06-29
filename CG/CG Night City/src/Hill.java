import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Shape;
import java.awt.geom.Arc2D;

public class Hill {
    private int x, y, width, height;
    private Color color;

    public Hill(int x, int y, int width, int height, Color color) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.color = color;
    }
    
    public Shape getShape() {
        return new Arc2D.Double(x, y, width, height * 2, 0, 180, Arc2D.CHORD);
    }

    public void draw(Graphics2D g2d) {
        g2d.setColor(color);
        g2d.fillArc(x, y, width, height * 2, 0, 180);
    }
}