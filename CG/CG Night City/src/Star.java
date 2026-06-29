import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.util.Random;

public class Star {
    private int x, y, size;
    private Color baseColor;
    private int brightness;
    private Random rand;

    public Star(int x, int y) {
        this.x = x;
        this.y = y;
        this.rand = new Random();

        this.size = 7 + rand.nextInt(5);

        this.baseColor = Palette.STARS[rand.nextInt(Palette.STARS.length)];
        this.brightness = rand.nextBoolean() ? 100 : 40;
    }

    public void update() {
        if (rand.nextInt(10) == 0) {
            brightness = (brightness == 100) ? 40 : 100;
        }
    }

    private Color getCurrentColor() {
        int r = Math.min(255, baseColor.getRed() * brightness / 100);
        int g = Math.min(255, baseColor.getGreen() * brightness / 100);
        int b = Math.min(255, baseColor.getBlue() * brightness / 100);
        return new Color(r, g, b);
    }

    public void draw(Graphics2D g2d) {
    	
        g2d.setColor(getCurrentColor());
        g2d.fillOval(x, y, size, size);

        int wing = size;

        Polygon up = new Polygon(
                new int[]{x, x + size, x + size / 2},
                new int[]{y + size / 2, y + size / 2, y - wing},
                3
        );
        Polygon down = new Polygon(
                new int[]{x, x + size, x + size / 2},
                new int[]{y + size / 2, y + size / 2, y + size + wing},
                3
        );
        Polygon left = new Polygon(
                new int[]{x + size / 2, x + size / 2, x - wing},
                new int[]{y, y + size, y + size / 2},
                3
        );
        Polygon right = new Polygon(
                new int[]{x + size / 2, x + size / 2, x + size + wing},
                new int[]{y, y + size, y + size / 2},
                3
        );
        g2d.fill(up);
        g2d.fill(down);
        g2d.fill(left);
        g2d.fill(right);
    }
}
