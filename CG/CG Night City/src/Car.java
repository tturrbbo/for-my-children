import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.geom.AffineTransform;

public class Car {
    private double x, y;
    private double speed; 
    private double theta; 
    private double angle; 
    private double h, k; 
    private double a, b; 
    private double scale;

    public Car(double x, double y, double speed, double h, double k, double a, double b, double scale) {
        this.x = x;
        this.y = y;
        this.speed = speed;
        this.h = h;
        this.k = k;
        this.a = a;
        this.b = b;
        this.scale = scale;
        this.theta = Math.PI;
        updatePositionAndAngle(); 
    }

    public void update() {
        theta += speed;
        if (theta > 2 * Math.PI) theta -= 2 * Math.PI;
        updatePositionAndAngle();
    }

    private void updatePositionAndAngle() {
        x = h + a * Math.cos(theta);
        y = k + b * Math.sin(theta);

        double dx = -a * Math.sin(theta);
        double dy = b * Math.cos(theta);
        angle = Math.atan2(dy, dx);
    }

    public void draw(Graphics2D g2d) {
        AffineTransform oldTransform = g2d.getTransform();

        double centerX = x + 35 * scale;
        double centerY = y + 15 * scale;

        g2d.rotate(angle, centerX, centerY);

        g2d.setColor(Palette.CAR_COLOR);

        int[] baseX = {0, 50, 75, 90, 90, 70, 0, -10, -10};
        int[] baseY = {0, 0, 10, 10, 25, 30, 30, 20, 10};
        int nPoints = baseX.length;

        int[] xPointsScaled = new int[nPoints];
        int[] yPointsScaled = new int[nPoints];
        for (int i = 0; i < nPoints; i++) {
            xPointsScaled[i] = (int)(x + baseX[i] * scale);
            yPointsScaled[i] = (int)(y + baseY[i] * scale);
        }

        Polygon car = new Polygon(xPointsScaled, yPointsScaled, nPoints);
        g2d.drawPolygon(car);
        g2d.fillPolygon(car);

        g2d.setColor(Palette.CAR_WHEELS_COLOR);
        int wheelSize = (int)(16 * scale);
        g2d.fillOval((int)(x + 5 * scale), (int)(y + 20 * scale), wheelSize, wheelSize);
        g2d.fillOval((int)(x + 50 * scale), (int)(y + 20 * scale), wheelSize, wheelSize);

        g2d.setTransform(oldTransform);
    }
}

