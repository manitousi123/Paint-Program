package cs.utoronto.utm.assignment2.paint;

import java.util.List;

/**
 * Adds a shape on top of the drawing (used for drawing and pasting).
 */
public class AddShapeCommand implements Command {
    private final List<Shape> shapes;
    private final Shape shape;
    private int index;

    public AddShapeCommand(List<Shape> shapes, Shape shape) {
        this.shapes = shapes;
        this.shape = shape;
    }

    @Override
    public void execute() {
        index = shapes.size();
        shapes.add(shape);
    }

    @Override
    public void undo() {
        shapes.remove(index);
    }
}