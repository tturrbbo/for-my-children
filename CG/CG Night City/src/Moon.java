import java.awt.Graphics2D;
import java.awt.geom.Area;
import java.awt.geom.Ellipse2D;

public class Moon {
    private int x, y, radius;

    public Moon(int x, int y, int radius) {
        this.x = x;
        this.y = y;
        this.radius = radius;
    }

    public void draw(Graphics2D g2d) {
        Ellipse2D outer = new Ellipse2D.Double(x, y, radius, radius);
        Ellipse2D inner = new Ellipse2D.Double(x - radius * 0.3, y - radius * 0.1, radius, radius);

        Area crescent = new Area(outer);
        crescent.subtract(new Area(inner));

        g2d.setColor(Palette.MOON_COLOR);
        g2d.fill(crescent);
    }
}
