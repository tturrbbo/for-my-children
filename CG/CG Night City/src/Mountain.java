import java.awt.Graphics2D;
import java.awt.Polygon;
import java.util.Random;

public class Mountain {
	private int x, y, width, height;
    private Polygon body;
    private Polygon snowCap;

    public Mountain(int x, int y, int width, int height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;

        generateMountain();
        generateSnowCap();
    }

    private void generateMountain() {
        int[] xs = {x, x + width / 2, x + width};
        int[] ys = {y, y - height, y};
        body = new Polygon(xs, ys, 3);
    }

    private void generateSnowCap() {
        Random rand = new Random();
        
        int snowHeight = height / 5;
        int topY = y - height;
        int baseY = topY + snowHeight;
        double heightRatio = (double) (baseY - topY) / height; 
        int snowWidth = (int) (width * heightRatio);
        int leftBaseX = x + (width - snowWidth) / 2;
        int rightBaseX = leftBaseX + snowWidth; 
        int numMiddle = 3 + rand.nextInt(3);
        int numBottomPoints = numMiddle + 2; 
        int step = snowWidth / (numBottomPoints - 1);
        int totalPoints = 1 + numBottomPoints;
        int[] xs = new int[totalPoints];
        int[] ys = new int[totalPoints];
        
        xs[0] = x + width / 2;
        ys[0] = topY;
        xs[1] = leftBaseX;
        ys[1] = baseY;
        
        for (int i = 1; i <= numMiddle; i++) {
            xs[1 + i] = leftBaseX + i * step;
            int offset = rand.nextInt(snowHeight / 3);
            ys[1 + i] = baseY + (i % 2 == 1 ? -offset : offset);
        }
        
        xs[1 + numMiddle + 1] = rightBaseX;
        ys[1 + numMiddle + 1] = baseY;
        
        snowCap = new Polygon(xs, ys, totalPoints);
    }

    public void draw(Graphics2D g2d) {
        g2d.setColor(Palette.MOUNTAIN_COLOR);
        g2d.fillPolygon(body);
        g2d.setColor(Palette.SNOW_COLOR);
        g2d.fillPolygon(snowCap);
    }
}
