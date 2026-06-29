import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Polygon;

public class Airplane {
    private int x, y;
    private int speed;
    private double scale;
    private String bannerText = "GOOD NIGHT, CITY!";

    private int bannerWidth = 350;
    private int bannerHeight = 70;
    private int bannerOffsetX = -600;
    private int bannerOffsetY = 120;
    private static final int BASE_AIRPLANE_LENGTH = 360;
    private int scaledLength;

    public Airplane(int x, int y, int speed, double scale) {
        this.x = x;
        this.y = y;
        this.speed = speed;
        this.scale = scale;
        this.scaledLength = (int)(BASE_AIRPLANE_LENGTH * scale);
    }

    public void move(int screenWidth) {
        x += speed;
        if (x - Math.abs((int)(bannerOffsetX * scale)) > screenWidth) {
            x = -scaledLength;
        }
    }

    public void draw(Graphics2D g2d) {
        g2d.setColor(Palette.AIRPLANE_COLOR);
        int[] xPoints = {
            x + (int)(0 * scale), x + (int)(40 * scale), x + (int)(80 * scale),
            x + (int)(200 * scale), x + (int)(240 * scale), x + (int)(260 * scale),
            x + (int)(220 * scale), x + (int)(130 * scale), x + (int)(70 * scale),
            x + (int)(30 * scale), x + (int)(50 * scale), x + (int)(-70 * scale),
            x + (int)(-90 * scale), x + (int)(-80 * scale), x + (int)(-100 * scale),
            x + (int)(-70 * scale), x + (int)(-40 * scale), x + (int)(25 * scale)
        };

        int[] yPoints = {
            y + (int)(0 * scale), y + (int)(0 * scale), y + (int)(40 * scale),
            y + (int)(30 * scale), y + (int)(50 * scale), y + (int)(70 * scale),
            y + (int)(100 * scale), y + (int)(110 * scale), y + (int)(170 * scale),
            y + (int)(170 * scale), y + (int)(110 * scale), y + (int)(110 * scale),
            y + (int)(100 * scale), y + (int)(90 * scale), y + (int)(50 * scale),
            y + (int)(50 * scale), y + (int)(70 * scale), y + (int)(50 * scale)
        };

        Polygon airplane = new Polygon(xPoints, yPoints, xPoints.length);
        g2d.drawPolygon(airplane);
        g2d.fillPolygon(airplane);
        
        g2d.setColor(Palette.AIRPLANE_WINDOW_COLOR);
        g2d.fillOval(
            x + (int)(200 * scale),
            y + (int)(45 * scale),
            (int)(30 * scale),
            (int)(23 * scale)
        );

        int bannerX = x + (int)(bannerOffsetX * scale);
        int bannerY = y + (int)(bannerOffsetY * scale);
        int scaledBannerWidth = (int)(bannerWidth * scale);
        int scaledBannerHeight = (int)(bannerHeight * scale);

        g2d.setColor(Palette.BANNER_COLOR);
        g2d.fillRoundRect(bannerX, bannerY, scaledBannerWidth, scaledBannerHeight,
                (int)(20 * scale), (int)(20 * scale));

        g2d.setFont(new Font("Arial", Font.BOLD, (int)(32 * scale)));
        int textWidth = g2d.getFontMetrics().stringWidth(bannerText);
        int textX = bannerX + (scaledBannerWidth - textWidth) / 2;
        int textY = bannerY + (scaledBannerHeight + g2d.getFontMetrics().getAscent()) / 2 - (int)(5 * scale);

        for (int i = 3; i > 0; i--) {
            g2d.setColor(new Color(255, 105, 180, 100 / i));
            g2d.drawString(bannerText, textX - i, textY);
            g2d.drawString(bannerText, textX + i, textY);
            g2d.drawString(bannerText, textX, textY - i);
            g2d.drawString(bannerText, textX, textY + i);
        }

        g2d.setColor(Palette.NEON_LETTERS_COLOR);
        g2d.drawString(bannerText, textX, textY);
        g2d.setStroke(new BasicStroke((float)(3f * scale)));
        g2d.setColor(Palette.BANNER_LINE_COLOR);
        g2d.drawLine(
            x + (int)(50 * scale),
            y + (int)(50 * scale),
            bannerX + scaledBannerWidth,
            bannerY + scaledBannerHeight / 2
        );
        g2d.setStroke(new BasicStroke(1f));
    }
}

