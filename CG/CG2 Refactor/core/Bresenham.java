package core;

import java.awt.Color;
import java.awt.Graphics2D;

public class Bresenham {

    public static void drawCircle(Graphics2D g, int centerX, int centerY, int radius, Color color) {
        int x = 0;
        int y = radius;
        int d = 3 - 2 * radius;

        while (x <= y) {
            drawSymmetricPoints(g, centerX, centerY, x, y, color);
            if (d < 0) {
                d += 4 * x + 6;
            } else {
                d += 4 * (x - y) + 10;
                y--;
            }
            x++;
        }
    }

    public static void drawArc(Graphics2D g, int centerX, int centerY, int radius,
                               double startAngle, double endAngle,
                               Color startColor, Color endColor, boolean inverted) {

        double normStart = normalizeAngle(startAngle);
        double normEnd = normalizeAngle(endAngle);

        if (Math.abs(normEnd - normStart) < 1e-6 || Math.abs(normEnd - normStart - 2 * Math.PI) < 1e-6) {
            drawCircle(g, centerX, centerY, radius, startColor);
            return;
        }

        if (inverted) {
            double tmp = normStart;
            normStart = normEnd;
            normEnd = (tmp + 2 * Math.PI) % (2 * Math.PI);
        }

        int x = 0;
        int y = radius;
        int d = 3 - 2 * radius;

        double totalArc = (normEnd - normStart + 2 * Math.PI) % (2 * Math.PI);

        while (x <= y) {
            int[][] points = {
                {x, y}, {-x, y}, {x, -y}, {-x, -y},
                {y, x}, {-y, x}, {y, -x}, {-y, -x}
            };

            for (int[] p : points) {
                double angle = Math.atan2(-p[1], p[0]);
                angle = (angle + 2 * Math.PI) % (2 * Math.PI);

                if (isAngleInArc(angle, normStart, normEnd)) {
                    double currentArc = (angle - normStart + 2 * Math.PI) % (2 * Math.PI);
                    double t = currentArc / totalArc;

                    Color color = interpolateColor(startColor, endColor, t);
                    g.setColor(color);
                    g.fillRect(centerX + p[0], centerY + p[1], 1, 1);
                }
            }

            if (d < 0) {
                d += 4 * x + 6;
            } else {
                d += 4 * (x - y) + 10;
                y--;
            }
            x++;
        }
    }

    public static void drawLine(Graphics2D g, int x0, int y0, int x1, int y1, Color color) {
        int dx = Math.abs(x1 - x0);
        int dy = Math.abs(y1 - y0);
        int sx = x0 < x1 ? 1 : -1;
        int sy = y0 < y1 ? 1 : -1;
        int err = dx - dy;

        while (true) {
            g.setColor(color);
            g.fillRect(x0, y0, 1, 1);

            if (x0 == x1 && y0 == y1) break;

            int e2 = 2 * err;
            if (e2 > -dy) {
                err -= dy;
                x0 += sx;
            }
            if (e2 < dx) {
                err += dx;
                y0 += sy;
            }
        }
    }

    private static void drawSymmetricPoints(Graphics2D g, int cx, int cy, int x, int y, Color c) {
        g.setColor(c);
        int[][] offsets = {{x,y}, {-x,y}, {x,-y}, {-x,-y}, {y,x}, {-y,x}, {y,-x}, {-y,-x}};
        for (int[] off : offsets) {
            g.fillRect(cx + off[0], cy + off[1], 1, 1);
        }
    }

    private static double normalizeAngle(double angle) {
        return (angle % (2 * Math.PI) + 2 * Math.PI) % (2 * Math.PI);
    }

    private static boolean isAngleInArc(double angle, double start, double end) {
        if (start <= end) {
            return angle >= start && angle <= end;
        } else {
            return angle >= start || angle <= end;
        }
    }

    private static Color interpolateColor(Color c1, Color c2, double t) {
        t = Math.max(0, Math.min(1, t));
        int r = (int) (c1.getRed()   + t * (c2.getRed()   - c1.getRed()));
        int g = (int) (c1.getGreen() + t * (c2.getGreen() - c1.getGreen()));
        int b = (int) (c1.getBlue()  + t * (c2.getBlue()  - c1.getBlue()));
        return new Color(r, g, b);
    }
}
