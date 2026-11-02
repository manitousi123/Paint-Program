package cs.utoronto.utm.assignment2.paint;

import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

public class OvalTool implements DrawingTool {
    public OvalTool(PaintModel model) {this.model = model;}
    private final PaintModel model;
    private Oval preview;

    @Override
    public void mousePressed(Point p) { preview = new Oval(p,p);}

    @Override
    public void mouseDragged(Point p) {
        if (preview != null) {preview.setC2(p);}
    }

    @Override
    public void mouseReleased(Point p) {
        if (preview == null) {return;}
        preview.setC2(p);
        Oval completed = preview;
        preview = null;
        model.addOval(completed);
    }
    @Override
    public void drawPreview(GraphicsContext graphics) {
        if (preview == null) {return;}

        Point first = preview.getC1();
        Point second = preview.getC2();

        graphics.setFill(Color.MAGENTA);
        graphics.fillOval(
                Math.min(first.x, second.x),
                Math.min(first.y, second.y),
                Math.abs(second.x - first.x),
                Math.abs(second.y - first.y)
        );
    }

    @Override
    public void cancel() {
        preview = null;
    }

}

