package cs.utoronto.utm.assignment2.paint;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.shape.StrokeLineJoin;
import java.util.ArrayList;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.Map;
import javafx.geometry.BoundingBox;
import javafx.geometry.Rectangle2D;

/** Removes painted pixels from affected objects; each stroke is one undoable change. */
public class EraserTool implements DrawingTool {
    /** Eraser size is 4x the line width, but at least 8px. */
    private static final double MIN_SIZE = 8;
    private static final double SIZE_PER_LINE_WIDTH = 4;

    private final PaintModel model;
    private final List<Point> points = new ArrayList<>();
    private double size;
    private double areaWidth = PaintPanel.INITIAL_SIZE;
    private double areaHeight = PaintPanel.INITIAL_SIZE;
    private double areaMinX, areaMinY;

    public EraserTool(PaintModel model) { this.model = model; }

    @Override
    public void drawingAreaChanged(double width, double height) {
        drawingAreaChanged(new Rectangle2D(0, 0, width, height));
    }
    @Override
    public void drawingAreaChanged(Rectangle2D bounds) {
        areaMinX = bounds.getMinX(); areaMinY = bounds.getMinY();
        areaWidth = bounds.getWidth(); areaHeight = bounds.getHeight();
    }

    @Override
    public void mousePressed(Point point) {
        points.clear();
        points.add(point);
        size = Math.max(MIN_SIZE, model.getCurrentStyle().getLineWidth() * SIZE_PER_LINE_WIDTH);
    }

    @Override
    public void mouseDragged(Point point) {
        if (points.isEmpty()) { return; }
        Point previous = points.get(points.size() - 1);
        if (previous.x != point.x || previous.y != point.y) { points.add(point); }
    }

    @Override
    public void mouseReleased(Point point) {
        if (points.isEmpty()) { return; }
        mouseDragged(point);
        // Box around the whole stroke so we only redo shapes it touches.
        double minX = Double.POSITIVE_INFINITY, minY = Double.POSITIVE_INFINITY;
        double maxX = Double.NEGATIVE_INFINITY, maxY = Double.NEGATIVE_INFINITY;
        for (Point p : points) {
            minX = Math.min(minX, p.x); minY = Math.min(minY, p.y);
            maxX = Math.max(maxX, p.x); maxY = Math.max(maxY, p.y);
        }
        minX = Math.max(areaMinX, Math.floor(minX - size / 2 - 1));
        minY = Math.max(areaMinY, Math.floor(minY - size / 2 - 1));
        maxX = Math.min(areaMinX + areaWidth, Math.ceil(maxX + size / 2 + 1));
        maxY = Math.min(areaMinY + areaHeight, Math.ceil(maxY + size / 2 + 1));
        var bounds = new BoundingBox(minX, minY, Math.max(1, maxX - minX), Math.max(1, maxY - minY));
        Map<Shape, Shape> replacements = new LinkedHashMap<>();
        for (Shape shape : model.getShapes()) {
            Shape erased = ErasedShape.erase(shape, bounds, this::drawPreview);
            if (erased != shape) { replacements.put(shape, erased); }
        }
        points.clear();
        model.replaceShapes(replacements);
    }

    @Override
    public void drawPreview(GraphicsContext graphics) {
        if (points.isEmpty()) { return; }
        graphics.save();
        graphics.setFill(Color.WHITE);
        graphics.setStroke(Color.WHITE);
        graphics.setLineWidth(size);
        graphics.setLineCap(StrokeLineCap.ROUND);
        graphics.setLineJoin(StrokeLineJoin.ROUND);
        Point first = points.get(0);
        if (points.size() == 1) { graphics.fillOval(first.x - size / 2, first.y - size / 2, size, size); }
        else {
            graphics.beginPath(); graphics.moveTo(first.x, first.y);
            for (int i = 1; i < points.size(); i++) { graphics.lineTo(points.get(i).x, points.get(i).y); }
            graphics.stroke();
        }
        graphics.restore();
    }

    @Override
    public void cancel() { points.clear(); }
}
