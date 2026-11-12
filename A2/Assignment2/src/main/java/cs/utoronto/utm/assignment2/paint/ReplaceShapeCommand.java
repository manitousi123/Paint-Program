package cs.utoronto.utm.assignment2.paint;

import java.util.List;

/**
 * Swaps one shape for another in the same layer (used for moving a shape).
 */
public class ReplaceShapeCommand implements Command {
    private final List<Shape> shapes;
    private final Shape oldShape;
    private final Shape newShape;
    private int index;

    public ReplaceShapeCommand(List<Shape> shapes, Shape oldShape, Shape newShape) {
        this.shapes = shapes;
        this.oldShape = oldShape;
        this.newShape = newShape;
    }

    @Override
    public void execute() {
        index = shapes.indexOf(oldShape);
        shapes.set(index, newShape);
    }

    @Override
    public void undo() {
        shapes.set(index, oldShape);
    }
}