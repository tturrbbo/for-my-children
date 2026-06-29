import java.awt.Color;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;

import shapes.Arc;
import shapes.Circle;
import shapes.Pacman;
import ui.CanvasPanel;
import ui.CircleDrawingApp;

public class Main {

	public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
        	
        	JFrame frame = new JFrame("Рисование по Брезенхему");
        	frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        	frame.setExtendedState(JFrame.MAXIMIZED_BOTH);
        	
        	CanvasPanel canvas = new CanvasPanel();
        	frame.add(canvas);
        	
        	canvas.addShape(new Circle(100, 100, 80, Color.BLACK));
        	
        	canvas.addShape(new Arc(200, 100, 80, 0, Math.PI / 2, Color.BLACK, Color.BLACK, false)); // 1-я четверть (0–90°)
        	canvas.addShape(new Arc(400, 100, 80, Math.PI / 2, Math.PI, Color.BLACK, Color.BLACK, false)); // 2-я четверть (90–180°)
        	canvas.addShape(new Arc(600, 100, 80, Math.PI, 3 * Math.PI / 2, Color.BLACK, Color.BLACK, false)); // 3-я четверть (180–270°)
        	canvas.addShape(new Arc(700, 100, 80, 3 * Math.PI / 2, 2 * Math.PI, Color.BLACK, Color.BLACK, false)); // 4-я четверть (270–360°)
        	
        	canvas.addShape(new Arc(900, 100, 80, 0,  Math.PI, Color.BLACK, Color.BLACK, false)); // полуокружность 1-2 четверть(0–180°)
        	canvas.addShape(new Arc(1100, 100, 80, Math.PI / 2, 3 * Math.PI / 2, Color.BLACK, Color.BLACK, false)); // полуокружность 2-3 четверть(90–270°)
        	canvas.addShape(new Arc(1250, 100, 80, Math.PI,  2 * Math.PI, Color.BLACK, Color.BLACK, false)); // полуокружность 3-4 четверть(180–360°)
        	canvas.addShape(new Arc(1400, 100, 80, -Math.PI / 2, Math.PI / 2, Color.BLACK, Color.BLACK, false)); // полуокружность 4-1 четверть(-90–90°)
        	
        	canvas.addShape(new Arc(100, 300, 80,  0,  3 * Math.PI / 2, Color.BLACK, Color.BLACK, false)); // три четверть 1-3 четверть(0–270°)
        	canvas.addShape(new Arc(300, 300, 80,  Math.PI / 2, 2 * Math.PI, Color.BLACK, Color.BLACK, false)); // три четверть 2-4 четверть(90–360°)
        	canvas.addShape(new Arc(500, 300, 80,  -Math.PI, Math.PI / 2, Color.BLACK, Color.BLACK, false)); // три четверть 3-1 четверть(-180–90°)
        	canvas.addShape(new Arc(700, 300, 80,  -Math.PI / 2, Math.PI, Color.BLACK, Color.BLACK, false)); // три четверть 4-2 четверть(-90–180°)
        	
        	canvas.addShape(new Pacman(900, 300, 80, Math.toRadians(45), Math.toRadians(305), Color.BLACK, Color.BLACK)); // пакмен смотрит вправо
        	canvas.addShape(new Pacman(1100, 300, 80, Math.toRadians(135), Math.toRadians(405), Color.BLACK, Color.BLACK)); // пакмен смотрит вверх
        	canvas.addShape(new Pacman(1250, 300, 80, Math.toRadians(-135), Math.toRadians(135), Color.BLACK, Color.BLACK)); // пакмен смотрит влево
        	canvas.addShape(new Pacman(1450, 300, 80, Math.toRadians(-45), Math.toRadians(225), Color.BLACK, Color.BLACK)); // пакмен смотрит вниз
        	
	        canvas.addShape(new Arc(100, 500, 80,  -Math.PI / 2, Math.PI/4, Color.BLACK, Color.BLACK, false));
	        canvas.addShape(new Arc(300, 500, 80,  -Math.PI / 2, Math.PI/4, Color.BLACK, Color.BLACK, true));
	        canvas.addShape(new Arc(500, 500, 80,  -Math.PI / 4, Math.PI/4, Color.BLACK, Color.BLACK, false));
	        canvas.addShape(new Arc(700, 500, 80,  -Math.PI / 4, Math.PI/4, Color.BLACK, Color.BLACK, true));
	        canvas.addShape(new Arc(900, 500, 80,  -Math.PI / 8, Math.PI, Color.BLACK, Color.BLACK, false));
	        canvas.addShape(new Arc(1100, 500, 80,  -Math.PI / 8, Math.PI, Color.BLACK, Color.BLACK, true));
	        canvas.addShape(new Arc(1300, 500, 80,  Math.PI / 2,  4 * Math.PI / 5, Color.BLACK, Color.BLACK, false));
	        canvas.addShape(new Arc(1450, 500, 80,  Math.PI / 2,  4 * Math.PI / 5, Color.BLACK, Color.BLACK, true));
          
	        canvas.addShape(new Arc(100, 700, 80,  -Math.PI / 2, Math.PI/4, Color.BLUE, Color.ORANGE, false));
	        canvas.addShape(new Arc(300, 700, 80,  -Math.PI / 2, Math.PI/4, Color.GREEN, Color.YELLOW, true));
	        canvas.addShape(new Arc(500, 700, 80,  -Math.PI / 4, Math.PI/4, Color.RED, Color.GREEN, false));
	        canvas.addShape(new Arc(700, 700, 80,  -Math.PI, Math.PI / 2, Color.CYAN, Color.MAGENTA, false)); 
	        canvas.addShape(new Arc(900, 700, 80, 0,  Math.PI, Color.RED, Color.YELLOW, false));
        
	        canvas.addShape(new Pacman(1100, 700, 80, Math.toRadians(45), Math.toRadians(305), Color.CYAN, Color.ORANGE));
        	
        	
        	frame.setVisible(true);
        	
        	new CircleDrawingApp().setVisible(true);
        });
	}

}
