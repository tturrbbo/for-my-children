import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Area;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JPanel;
import javax.swing.Timer;

public class NightCityScene extends JPanel{
	
    private List<Star> stars = new ArrayList<>();
    private List<Mountain> mountains = new ArrayList<>();
    private List<Hill> forwardHills = new ArrayList<>();
    private List<Hill> backwardHills = new ArrayList<>();
    private List<Building> buildings = new ArrayList<>();
    private List<Lamp> lamps = new ArrayList<Lamp>();
    private List<FallingStar> fallingStars = new ArrayList<>();

    private Road road = new Road(0, 730, 250, 650, 300, 640, 30);
    private Moon moon = new Moon(900, 50, 150);
    private Airplane airplane = new Airplane(700, 200, 5, 0.8);
    private Campfire campfire = new Campfire(1100, 700, 200);
    private Car car = new Car(50, 50, 0.02, 250, 714, 325, 80, 1);
	
	public NightCityScene() {
		this.setPreferredSize(new Dimension(500,500));
		
		buildings.add(new Building(430, 580, 70, 150, 4, 2));
		buildings.add(new Building(535, 500, 70, 150, 3, 2));
		buildings.add(new Building(620, 570, 70, 150, 3, 2));
		buildings.add(new Building(730, 500, 100, 180, 3, 3));
		buildings.add(new Building(860, 540, 85, 130, 3, 3));
		buildings.add(new Building(1000, 480, 85, 180, 4, 3));
		buildings.add(new Building(1130, 480, 85, 150, 3, 3));
		buildings.add(new Building(1250, 510, 85, 150, 2, 2));
		
		backwardHills.add(new Hill(-150, 640, 1400, 200, Palette.BACKWARD_HILL_COLOR));
		backwardHills.add(new Hill(600, 620, 1200, 150, Palette.BACKWARD_HILL_COLOR));
		forwardHills.add(new Hill(-350, 750, 1400, 200, Palette.FORWARD_HILL_COLOR));
		forwardHills.add(new Hill(500, 660, 1400, 200, Palette.FORWARD_HILL_COLOR));
		
		stars.add(new Star(50, 50));
		stars.add(new Star(200, 100));
		stars.add(new Star(400, 75));
		stars.add(new Star(600, 120));
		stars.add(new Star(800, 90));
		stars.add(new Star(1200, 60));
		stars.add(new Star(1400, 100));
		stars.add(new Star(100, 180));
		stars.add(new Star(300, 200));
		stars.add(new Star(500, 170));
		stars.add(new Star(650, 250));
		stars.add(new Star(830, 200));
		stars.add(new Star(1100, 220));
		stars.add(new Star(1250, 190));
		stars.add(new Star(1450, 210));
		stars.add(new Star(50, 330));
		stars.add(new Star(170, 270));
		stars.add(new Star(350, 290));
		stars.add(new Star(460, 250));
		stars.add(new Star(550, 350));
		stars.add(new Star(800, 300));
		stars.add(new Star(1000, 330));
		stars.add(new Star(1300, 300));
		stars.add(new Star(1400, 330));
		
		stars.add(new Star(100, 440));
		stars.add(new Star(240, 370));
		stars.add(new Star(390, 420));
		stars.add(new Star(850, 400));
		stars.add(new Star(1010, 440));
		stars.add(new Star(1350, 400));
		stars.add(new Star(230, 500));
		stars.add(new Star(50, 520));
		stars.add(new Star(1470, 500));
		
		mountains.add(new Mountain(270, 700, 850, 400));
		mountains.add(new Mountain(630, 700, 600, 300));
		mountains.add(new Mountain(850, 700, 700, 450));
		
		lamps.add(new Lamp(40, 620, 130, 10));
		lamps.add(new Lamp(150, 600, 130, 8));
		lamps.add(new Lamp(230, 600, 110, 6));
		lamps.add(new Lamp(300, 610, 60, 4));
		
		Timer animationTimer = new Timer(16, e -> {
		    for (FallingStar fs : new ArrayList<>(fallingStars)) {
		        fs.update();
		        if (fs.isOutOfScreen(getWidth(), getHeight())) {
		            fallingStars.remove(fs);
		        }
		    }
		    car.update();
		    airplane.move(getWidth());
		    repaint();
		});
		animationTimer.start();
		
        Timer eventTimer = new Timer(300, e -> {
        	for (Star star : stars) star.update();
        	for (Building building : buildings) building.update();
            repaint();
        });
        eventTimer.start();
        
        Lamp blinkingLamp = lamps.get(1);
        blinkingLamp.setBlinking(true);
        
        Timer blinkingLampTimer = new Timer(7000, e -> {
            blinkingLamp.setBlinking(true);
            blinkingLamp.toggleBrightness(); 
            repaint();

            new Timer(1000, e2 -> {
                blinkingLamp.toggleBrightness();
                repaint();
            }) {{
                setRepeats(false);
                start();
            }};
        });
        blinkingLampTimer.start();
        
        Timer fallingStarsSpawnTimer = new Timer(8000, e -> {
            int startX = 800 + (int)(Math.random()*500); 
            int startY = 50 + (int)(Math.random()*100);
            fallingStars.add(new FallingStar(startX, startY, 5, 155, 10)); 
        });
        fallingStarsSpawnTimer.start();
        
        Timer campfireTimer = new Timer(200, e ->{
        	campfire.updateFlame();
        });
        campfireTimer.start();
	}

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setColor(Palette.NIGHT_SKY_COLOR);
        g2d.fillRect(0, 0, getWidth(), getHeight());
        
        for (FallingStar fs : fallingStars) fs.draw(g2d);
        
        moon.draw(g2d);

        for (Star star : stars) star.draw(g2d);
        for (Lamp lamp : lamps) lamp.draw(g2d);
        car.draw(g2d);
        for (Mountain mountain : mountains) mountain.draw(g2d);
        for (Hill hill : backwardHills) hill.draw(g2d);
        for (Hill hill : forwardHills) hill.draw(g2d);
        for (Building building : buildings) building.draw(g2d);
        
        Area intersection = new Area(road.getShape());
        intersection.intersect(new Area(backwardHills.get(0).getShape()));
        g2d.setColor(Palette.ROAD_COLOR);
        g2d.fill(intersection);
        
        airplane.draw(g2d);
        campfire.draw(g2d);
    }
}



