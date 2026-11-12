package cs.utoronto.utm.assignment2.paint;

import java.util.List;

/**
 * Removes one shape from anywhere in the drawing (used for cut).
 * Remembers the shape's position so undo puts it back at the same layer.
 */
public class RemoveShapeCommand implements Command {
    private final List<Shape> shapes;
    private final Shape shape;
    private int index;

    public RemoveShapeCommand(List<Shape> shapes, Shape shape) {
        this.shapes = shapes;
        this.shape = shape;
    }

    @Override
    public void execute() {
        index = shapes.indexOf(shape);
        shapes.remove(index);
    }

    @Override
    public void undo() {
        shapes.add(index, shape);
    }
}