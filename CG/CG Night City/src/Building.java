import java.awt.Graphics2D;
import java.util.Random;

public class Building {
    private int x, y, width, height;
    private int rows, cols;
    private boolean[][] windows;
    private Random rand = new Random();

    public Building(int x, int y, int width, int height, int rows, int cols) {
        this.x = x;
        this.y = y;
        this.width = Math.max(20, width);
        this.height = Math.max(20, height); 
        this.rows = Math.max(1, rows); 
        this.cols = Math.max(1, cols); 

        windows = new boolean[rows][cols];
        
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                windows[r][c] = rand.nextBoolean();
            }
        }
    }

    public void update() {
        if (rand.nextInt(3) == 0) {
            int r = rand.nextInt(rows);
            int c = rand.nextInt(cols);
            windows[r][c] = !windows[r][c];
        }
    }

    public void draw(Graphics2D g2d) {
        g2d.setColor(Palette.BUILDING_COLOR);
        g2d.fillRect(x, y, width, height);

        int winW = width / cols;
        int winH = height / rows;

        double windowScale = 0.6;

        int scaledWinW = (int) (winW * windowScale);
        int scaledWinH = (int) (winH * windowScale);

        scaledWinW = Math.max(4, scaledWinW);
        scaledWinH = Math.max(4, scaledWinH);

        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                int wx = x + c * winW + (winW - scaledWinW) / 2;
                int wy = y + r * winH + (winH - scaledWinH) / 2;

                g2d.setColor(windows[r][c] ? Palette.BUILDING_WINDOW_LIGHT : Palette.BUILDING_WINDOW_DARK);
                g2d.fillRect(wx, wy, scaledWinW, scaledWinH);
            }
        }
    }
}
