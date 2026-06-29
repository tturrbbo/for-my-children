import java.awt.*;

public class FallingStar {
    private double x, y;
    private double speed;
    private double angle;
    private int size;
    private Color color;

    public FallingStar(int startX, int startY, double speed, double angleDeg, int size) {
        this.x = startX;
        this.y = startY;
        this.speed = speed;
        this.angle = Math.toRadians(angleDeg);
        this.size = size;
        this.color = Palette.FALLING_STAR_COLOR;
    }

    public void update() {
        x += speed * Math.cos(angle);
        y += speed * Math.sin(angle);
    }

    public void draw(Graphics2D g2d) {
        double tailLength = 120;
        double tailX = x - tailLength * Math.cos(angle);
        double tailY = y - tailLength * Math.sin(angle);

        GradientPaint gp = new GradientPaint(
                (float)x, (float)y, new Color(color.getRed(), color.getGreen(), color.getBlue(), 200),
                (float)tailX, (float)tailY, new Color(color.getRed(), color.getGreen(), color.getBlue(), 0)
        );
        Paint oldPaint = g2d.getPaint();
        g2d.setPaint(gp);

        Stroke oldStroke = g2d.getStroke();
        g2d.setStroke(new BasicStroke(size * 0.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

        g2d.drawLine((int)x, (int)y, (int)tailX, (int)tailY);

        g2d.setPaint(oldPaint);
        g2d.setStroke(oldStroke);

        g2d.setColor(color);
        g2d.fillOval((int)x - size/2, (int)y - size/2, size, size);
    }

    public boolean isOutOfScreen(int width, int height) {
        return x < -150 || y > height + 150;
    }
}

