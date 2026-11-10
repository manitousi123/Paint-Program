package cs.utoronto.utm.assignment2.paint;

import javafx.scene.paint.Color;
import java.util.Objects;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Observable;
import java.util.Deque;
import java.util.ArrayDeque;

public class PaintModel extends Observable {
    /**
     * Shapes on the canvas, oldest first. The last element is the top of
     * the undo of the undo stack.
     */
    private final List<Shape> shapes = new ArrayList<>();

    /**
     * Shapes removed by undo, the most recently undone shape is on top.
     */
    private final Deque<Shape> redoStack = new ArrayDeque<>();
    private DrawingStyle currentStyle = new DrawingStyle(Color.BLACK);

    /**
     * Adds a new shape, drawing something new discards the redo history.
     */
    public void addShape(Shape shape) {
        shapes.add(shape);
        redoStack.clear();
        notifyChanged();
    }

    /**
     * Removes the most recent shape and keeps it so it can be redone.
     */
    public void undo() {
        if (shapes.isEmpty()) {
            return;
        }
        redoStack.push(shapes.removeLast());
        notifyChanged();
    }

    /**
     * Restores the recently most undone shape.
     */
    public void redo() {
        if (redoStack.isEmpty()) {
            return;
        }
        shapes.add(redoStack.pop());
        notifyChanged();
    }

    /**
     * Removes every shape: this is final and it cannot be undone.
     */
    public void clear() {
        shapes.clear();
        redoStack.clear();
        notifyChanged();
    }

    /**
     * True when there is a shape on the canvas to undo.
     */
    public boolean canUndo() {
        return !shapes.isEmpty();
    }

    /**
     * True when there is an undone shape to bring back.
     */
    public boolean canRedo() {
        return !redoStack.isEmpty();
    }

    /**
     * True when there is something on the canvas to clear.
     */
    public boolean canClear() {
        return !shapes.isEmpty();
    }

    /**
     * Read-only view, in drawing order (oldest first).
     */
    public List<Shape> getShapes() {
        return Collections.unmodifiableList(shapes);
    }

    public DrawingStyle getCurrentStyle() {
        return currentStyle;
    }

    public void setCurrentStyle(DrawingStyle style) {
        currentStyle = Objects.requireNonNull(style);
    }

    private void notifyChanged() {
        this.setChanged();
        this.notifyObservers();
    }
}
