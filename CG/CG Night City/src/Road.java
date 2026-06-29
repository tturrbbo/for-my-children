import java.awt.BasicStroke;
import java.awt.Graphics2D;
import java.awt.Shape;
import java.awt.geom.QuadCurve2D;

public class Road {
    private int x1, y1, x2, y2, ctrlX, ctrlY;
    private int width;

    public Road(int x1, int y1, int ctrlX, int ctrlY, int x2, int y2, int width) {
        this.x1 = x1;
        this.y1 = y1;
        this.ctrlX = ctrlX;
        this.ctrlY = ctrlY;
        this.x2 = x2;
        this.y2 = y2;
        this.width = width;
    }
    
    public Shape getShape() {
        QuadCurve2D roadCurve = new QuadCurve2D.Float(x1, y1, ctrlX, ctrlY, x2, y2);
        return new BasicStroke(width, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND)
                .createStrokedShape(roadCurve);
    }

    public void draw(Graphics2D g2d) {
        QuadCurve2D roadCurve = new QuadCurve2D.Float(x1, y1, ctrlX, ctrlY, x2, y2);
        g2d.setColor(Palette.ROAD_COLOR);
        g2d.setStroke(new BasicStroke(width));
        g2d.draw(roadCurve);
    }
    
}