import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Polygon;

public class Lamp {
    private int x;
    private int y;
    private int height;
    private int width;

    private int lampHeight;
    private int lampBottomWidth;

    private Color baseColor = Palette.LAMP_BASE_COLOR;
    private Color brightColor = Palette.LAMP_BRIGHT_COLOR;
    
    private boolean isBlinking = false;
    private boolean isBright = false; 

    public Lamp(int x, int y, int height, int width) {
        this.x = x;
        this.y = y;
        this.height = height;
        this.width = width;
        this.lampHeight = height / 5;
        this.lampBottomWidth = width * 2;
    }

    public void setBlinking(boolean blinking) {
        this.isBlinking = blinking;
    }

    public void toggleBrightness() {
        if (isBlinking) {
            isBright = !isBright;
        }
    }

    public void draw(Graphics2D g2d) {
        g2d.setColor(Palette.LAMP_PILLAR_COLOR);

        int[] xPillarPoints = {x, x + width, x + width, x};
        int[] yPillarPoints = {y, y, y + height, y + height};
        Polygon pillar = new Polygon(xPillarPoints, yPillarPoints, 4);
        g2d.fillPolygon(pillar);

        int lampXCenter = x + width / 2;
        int lampYBottom = y;
        int lampYTop = y - lampHeight;

        int halfTop = width / 2;
        int halfBottom = lampBottomWidth / 2;

        int[] xLampPoints = {
            lampXCenter - halfTop,
            lampXCenter + halfTop,
            lampXCenter + halfBottom,
            lampXCenter - halfBottom
        };
        int[] yLampPoints = {
            lampYBottom,
            lampYBottom,
            lampYTop,
            lampYTop
        };

        if (isBlinking && isBright) {
            g2d.setColor(brightColor);
        } else {
            g2d.setColor(baseColor);
        }

        Polygon lamp = new Polygon(xLampPoints, yLampPoints, 4);
        g2d.fillPolygon(lamp);
    }
}

