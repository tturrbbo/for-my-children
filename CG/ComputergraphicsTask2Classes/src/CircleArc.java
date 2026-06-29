import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;

public class CircleArc extends JFrame {
    protected BufferedImage buffer;
    private JPanel canvas;

    public CircleArc() {
        setTitle("Circle and Arc Drawing");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        int canvasWidth = screenSize.width;
        int canvasHeight = screenSize.height;

        buffer = new BufferedImage(canvasWidth, canvasHeight, BufferedImage.TYPE_INT_RGB);
        
        Graphics2D g2d = buffer.createGraphics();
        g2d.setColor(Color.WHITE);
        g2d.fillRect(0, 0, buffer.getWidth(), buffer.getHeight());
        g2d.dispose();

        canvas = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.drawImage(buffer, 0, 0, null);
            }
        };
        canvas.setPreferredSize(new Dimension(canvasWidth, canvasHeight));

        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                if (getExtendedState() == JFrame.NORMAL) {
                    Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
                    int reducedWidth = (int) (screenSize.width * 0.75);
                    int reducedHeight = (int) (screenSize.height * 0.75);
                    setSize(reducedWidth, reducedHeight);
                }
            }
        });

        add(canvas);
    }

    public void repaintCanvas() {
        canvas.repaint();
    }
    
    public void drawCircle(int centerX, int centerY, int radius, Color color) {
        int x = 0;
        int y = radius;
        int d = 3 - 2 * radius;

        while (x <= y) {
            drawSymmetricPoints(centerX, centerY, x, y, color);
            if (d < 0) {
                d = d + 4 * x + 6;
            } else {
                d = d + 4 * (x - y) + 10;
                y--;
            }
            x++;
        }
    }
    
    public void drawArc(
            int centerX, int centerY, int radius,
            double startAngle, double endAngle,
            Color startColor, Color endColor, boolean inverted
    ) {
        double normStartAngle = (startAngle % (2 * Math.PI) + 2 * Math.PI) % (2 * Math.PI);
        double normEndAngle   = (endAngle % (2 * Math.PI) + 2 * Math.PI) % (2 * Math.PI);

        if (Math.abs(normEndAngle - normStartAngle) < 1e-6 ||
            Math.abs(normEndAngle - normStartAngle - 2 * Math.PI) < 1e-6) {
            drawCircle(centerX, centerY, radius, startColor);
            return;
        }

        if (inverted) {
            double tmp = normStartAngle;
            normStartAngle = normEndAngle;
            normEndAngle = (tmp + 2 * Math.PI) % (2 * Math.PI);
        }

        int x = 0;
        int y = radius;
        int d = 3 - 2 * radius;

        boolean firstPointFound = false;
        int startX = 0, startY = 0, endX = 0, endY = 0;
        double minStartDiff = Double.MAX_VALUE;
        double minEndDiff = Double.MAX_VALUE;

        while (x <= y) {
            int[][] points = {
                    { x,  y}, {-x,  y}, { x, -y}, {-x, -y},
                    { y,  x}, {-y,  x}, { y, -x}, {-y, -x}
            };

            for (int i = 0; i < points.length; i++) {
                double angle = Math.atan2(-points[i][1], points[i][0]);
                angle = (angle + 2 * Math.PI) % (2 * Math.PI);

                if (isAngleInArc(angle, normStartAngle, normEndAngle)) {
                    double totalArc = (normEndAngle - normStartAngle + 2 * Math.PI) % (2 * Math.PI);
                    double currentArc = (angle - normStartAngle + 2 * Math.PI) % (2 * Math.PI);
                    double t = currentArc / totalArc; // 0..1

                    Color pixelColor = interpolateColor(startColor, endColor, t);

                    putPixel(centerX + points[i][0], centerY + points[i][1], pixelColor);

                    double startDiff = Math.min(
                            Math.abs(angle - normStartAngle),
                            2 * Math.PI - Math.abs(angle - normStartAngle)
                    );
                    double endDiff = Math.min(
                            Math.abs(angle - normEndAngle),
                            2 * Math.PI - Math.abs(angle - normEndAngle)
                    );

                    if (!firstPointFound || startDiff < minStartDiff) {
                        startX = centerX + points[i][0];
                        startY = centerY + points[i][1];
                        minStartDiff = startDiff;
                        firstPointFound = true;
                    }
                    if (endDiff < minEndDiff) {
                        endX = centerX + points[i][0];
                        endY = centerY + points[i][1];
                        minEndDiff = endDiff;
                    }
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

        if (firstPointFound) {
            System.out.printf(
                    "Arc (%.1f° → %.1f°): Start (%d, %d), End (%d, %d)%n",
                    Math.toDegrees(startAngle), Math.toDegrees(endAngle),
                    startX, startY, endX, endY
            );
        }
    }
    
    private boolean isAngleInArc(double angle, double start, double end) {
        if (start <= end)
            return angle >= start && angle <= end;
        else
            return angle >= start || angle <= end;
    }

    public void drawPacmanOutline(
            int centerX, int centerY, int radius,
            double startAngle, double endAngle,
            Color startColor, Color endColor
    ) {
        drawArc(centerX, centerY, radius, startAngle, endAngle, startColor, endColor, false);

        int startX = centerX + (int) Math.round(radius * Math.cos(startAngle));
        int startY = centerY - (int) Math.round(radius * Math.sin(startAngle));

        int endX = centerX + (int) Math.round(radius * Math.cos(endAngle));
        int endY = centerY - (int) Math.round(radius * Math.sin(endAngle));

        drawLine(centerX, centerY, startX, startY, startColor);
        drawLine(centerX, centerY, endX, endY, endColor);
    }
    
    public void drawLine(int x0, int y0, int x1, int y1, Color color) {
        int dx = Math.abs(x1 - x0);
        int dy = Math.abs(y1 - y0);

        int sx = x0 < x1 ? 1 : -1;
        int sy = y0 < y1 ? 1 : -1;

        int err = dx - dy;

        while (true) {
            putPixel(x0, y0, color);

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
    
    private Color interpolateColor(Color c1, Color c2, double t) {
        int r = (int) Math.round(c1.getRed()   + t * (c2.getRed()   - c1.getRed()));
        int g = (int) Math.round(c1.getGreen() + t * (c2.getGreen() - c1.getGreen()));
        int b = (int) Math.round(c1.getBlue()  + t * (c2.getBlue()  - c1.getBlue()));
        return new Color(r, g, b);
    }
    
    private Color interpolateToBlack(Color c, double t) {
        int r = (int) (c.getRed()   * (1 - t));
        int g = (int) (c.getGreen() * (1 - t));
        int b = (int) (c.getBlue()  * (1 - t));
        return new Color(r, g, b);
    }
    
    public void putPixel(int x, int y, Color color) {
        if (x >= 0 && x < buffer.getWidth() && y >= 0 && y < buffer.getHeight()) {
            buffer.setRGB(x, y, color.getRGB());
        }
    }
    
    private void drawSymmetricPoints(int cx, int cy, int x, int y, Color c) {
        putPixel(cx + x, cy + y, c);
        putPixel(cx - x, cy + y, c);
        putPixel(cx + x, cy - y, c);
        putPixel(cx - x, cy - y, c);
        putPixel(cx + y, cy + x, c);
        putPixel(cx - y, cy + x, c);
        putPixel(cx + y, cy - x, c);
        putPixel(cx - y, cy - x, c);
    }
}