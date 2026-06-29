package ui;

import shapes.Drawable;
import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class CanvasPanel extends JPanel {
    private final List<Drawable> shapes = new ArrayList<>();
    private Drawable previewShape = null; 

    public CanvasPanel() {
        setBackground(Color.WHITE);
        setPreferredSize(new Dimension(800, 600));
    }

    public void addShape(Drawable shape) {
        shapes.add(shape);
        repaint();
    }

    public void setPreviewShape(Drawable preview) {
        this.previewShape = preview;
        repaint();
    }

    public void clearPreview() {
        this.previewShape = null;
        repaint();
    }

    public void clear() {
        shapes.clear();
        previewShape = null;
        repaint();
    }

    public void undoLast() {
        if (!shapes.isEmpty()) {
            shapes.remove(shapes.size() - 1);
            repaint();
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g.create();

        for (Drawable shape : shapes) {
            shape.draw(g2d);
        }

        if (previewShape != null) {
            Composite oldComposite = g2d.getComposite();
            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.8f));
            previewShape.draw(g2d);
            g2d.setComposite(oldComposite);
        }

        g2d.dispose();
    }
}
