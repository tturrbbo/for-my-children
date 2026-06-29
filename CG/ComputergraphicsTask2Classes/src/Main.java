import java.awt.Color;

import javax.swing.SwingUtilities;

public class Main {

	public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
        	
        	InteractiveCircleArcApp app2 = new InteractiveCircleArcApp();
            app2.setVisible(true);
            
            CircleArc app1 = new CircleArc();
            app1.setVisible(true);

            app1.drawCircle(100, 100, 80, Color.BLACK);
            
            app1.drawArc(200, 100, 80, 0, Math.PI / 2, Color.BLACK, Color.BLACK, false); // 1-я четверть (0–90°)
            app1.drawArc(400, 100, 80, Math.PI / 2, Math.PI, Color.BLACK, Color.BLACK, false); // 2-я четверть (90–180°)
            app1.drawArc(600, 100, 80, Math.PI, 3 * Math.PI / 2, Color.BLACK, Color.BLACK, false); // 3-я четверть (180–270°)
            app1.drawArc(700, 100, 80, 3 * Math.PI / 2, 2 * Math.PI, Color.BLACK, Color.BLACK, false); // 4-я четверть (270–360°)
            
            app1.drawArc(900, 100, 80, 0,  Math.PI, Color.BLACK, Color.BLACK, false); // полуокружность 1-2 четверть(0–180°)
            app1.drawArc(1100, 100, 80, Math.PI / 2, 3 * Math.PI / 2, Color.BLACK, Color.BLACK, false); // полуокружность 2-3 четверть(90–270°)
            app1.drawArc(1250, 100, 80, Math.PI,  2 * Math.PI, Color.BLACK, Color.BLACK, false); // полуокружность 3-4 четверть(180–360°)
            app1.drawArc(1400, 100, 80, -Math.PI / 2, Math.PI / 2, Color.BLACK, Color.BLACK, false); // полуокружность 4-1 четверть(-90–90°)
            
            app1.drawArc(100, 300, 80,  0,  3 * Math.PI / 2, Color.BLACK, Color.BLACK, false); // три четверть 1-3 четверть(0–270°)
            app1.drawArc(300, 300, 80,  Math.PI / 2, 2 * Math.PI, Color.BLACK, Color.BLACK, false); // три четверть 2-4 четверть(90–360°)
            app1.drawArc(500, 300, 80,  -Math.PI, Math.PI / 2, Color.BLACK, Color.BLACK, false); // три четверть 3-1 четверть(-180–90°)
            app1.drawArc(700, 300, 80,  -Math.PI / 2, Math.PI, Color.BLACK, Color.BLACK, false); // три четверть 4-2 четверть(-90–180°)
            
            app1.drawPacmanOutline(900, 300, 80, Math.toRadians(45), Math.toRadians(305), Color.BLACK, Color.BLACK); // пакмен смотрит вправо
            app1.drawPacmanOutline(1100, 300, 80, Math.toRadians(135), Math.toRadians(405), Color.BLACK, Color.BLACK); // пакмен смотрит вверх
            app1.drawPacmanOutline(1250, 300, 80, Math.toRadians(-135), Math.toRadians(135), Color.BLACK, Color.BLACK); // пакмен смотрит влево
            app1.drawPacmanOutline(1450, 300, 80, Math.toRadians(-45), Math.toRadians(225), Color.BLACK, Color.BLACK); // пакмен смотрит вниз
            
            app1.drawArc(100, 500, 80,  -Math.PI / 2, Math.PI/4, Color.BLACK, Color.BLACK, false);
            app1.drawArc(300, 500, 80,  -Math.PI / 2, Math.PI/4, Color.BLACK, Color.BLACK, true);
            app1.drawArc(500, 500, 80,  -Math.PI / 4, Math.PI/4, Color.BLACK, Color.BLACK, false);
            app1.drawArc(700, 500, 80,  -Math.PI / 4, Math.PI/4, Color.BLACK, Color.BLACK, true);
            app1.drawArc(900, 500, 80,  -Math.PI / 8, Math.PI, Color.BLACK, Color.BLACK, false);
            app1.drawArc(1100, 500, 80,  -Math.PI / 8, Math.PI, Color.BLACK, Color.BLACK, true);
            app1.drawArc(1300, 500, 80,  Math.PI / 2,  4 * Math.PI / 5, Color.BLACK, Color.BLACK, false);
            app1.drawArc(1450, 500, 80,  Math.PI / 2,  4 * Math.PI / 5, Color.BLACK, Color.BLACK, true);
            
            app1.drawArc(100, 700, 80,  -Math.PI / 2, Math.PI/4, Color.BLUE, Color.ORANGE, false);
            app1.drawArc(300, 700, 80,  -Math.PI / 2, Math.PI/4, Color.GREEN, Color.YELLOW, true);
            app1.drawArc(500, 700, 80,  -Math.PI / 4, Math.PI/4, Color.RED, Color.GREEN, false);
            app1.drawArc(700, 700, 80,  -Math.PI, Math.PI / 2, Color.CYAN, Color.MAGENTA, false); 
            app1.drawArc(900, 700, 80, 0,  Math.PI, Color.RED, Color.YELLOW, false);
            
            app1.drawPacmanOutline(1100, 700, 80, Math.toRadians(45), Math.toRadians(305), Color.CYAN, Color.ORANGE);
        });
	}

}
