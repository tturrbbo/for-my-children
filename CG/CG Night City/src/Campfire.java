import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.geom.GeneralPath;
import java.util.Random;

public class Campfire {
    private int x, y, size;
    private Random random = new Random();
    private int flameHeight, flameWidth;
    private Color topColor, bottomColor;

    public Campfire(int x, int y, int size) {
        this.x = x;
        this.y = y;
        this.size = size;
        updateFlame();
    }
    
    public void updateFlame() {
        flameHeight = size / 2 + random.nextInt(size / 3);
        flameWidth = size / 2 + random.nextInt(size / 4);
        topColor = new Color(255, 100 + random.nextInt(50), 0);
        bottomColor = new Color(255, 50 + random.nextInt(50), 0, 100);
    }
   
    public void draw(Graphics g) {
        Graphics2D g2d = (Graphics2D) g;
        g2d.setColor(Palette.LOGS_COLOR);

        int[] upperLogXPoints = {x - size / 3, x + size / 3, x + size / 3, x - size / 3};
        int[] upperLogYPoints = {y, y, y + size / 10, y + size / 10};
        int upperLogNPoints = 4;
        Polygon upperLog = new Polygon(upperLogXPoints, upperLogYPoints, upperLogNPoints);
	    g2d.drawPolygon(upperLog);
	    g2d.fillPolygon(upperLog);
	      
	    int[] lowerLogXPoints= {x, x + size / 8, x + size / 3, x + size / 5, x, x - size / 5, x - size / 3, x - size / 8};
	    int[] lowerLogYPoints= {y + size/10, y + size / 10, y + size / 5,y + size / 5, y + size / 10, y + size / 5, 
	    		y + size / 5, y + size/10};
	    int lowerLogNPoints = 8;
	      
	    Polygon lowerLog = new Polygon(lowerLogXPoints, lowerLogYPoints, lowerLogNPoints);
	    g2d.drawPolygon(lowerLog);
	    g2d.fillPolygon(lowerLog);

        int fx = x - flameWidth / 2;
        int fy = y - flameHeight;

        GeneralPath path = new GeneralPath();
        path.moveTo(fx + flameWidth / 2, fy);
        path.curveTo(fx + flameWidth / 3, fy + flameHeight / 4, 
                     fx, fy + 3 * flameHeight / 4,            
                     fx + flameWidth / 2, fy + flameHeight);
        path.curveTo(fx + flameWidth, fy + 3 * flameHeight / 4,     
                     fx + 2 * flameWidth / 3, fy + flameHeight / 4,
                     fx + flameWidth / 2, fy);
        path.closePath();

        GradientPaint gp = new GradientPaint(
            fx + flameWidth / 2, fy, topColor,
            fx + flameWidth / 2, fy + flameHeight, bottomColor
        );
        g2d.setPaint(gp);
        g2d.fill(path);

        g2d.setColor(new Color(255, 150, 0, 50));
        g2d.fillOval(fx - size / 20, fy - size / 20,
                     flameWidth + size / 10, flameHeight + size / 10);
    }
}
