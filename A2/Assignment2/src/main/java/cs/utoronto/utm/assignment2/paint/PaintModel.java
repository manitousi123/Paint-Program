package cs.utoronto.utm.assignment2.paint;

import javafx.scene.paint.Color;
import javafx.beans.property.ReadOnlyObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.ObjectProperty;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Observable;

/**
 * The model. Holds the shapes, the selected shape, the clipboard and the undo/redo stacks.
 * Every change to the shapes goes through a Command so it can be undone (except clear).
 * The view, paint panel and selection overlay observe it and update when it changes.
 */
public class PaintModel extends Observable {
    /** Shapes on the canvas, in drawing order (oldest first). */
    private final List<Shape> shapes = new ArrayList<>();

    /** Commands that can be undone; the most recent is on top. */
    private final Deque<Command> undoStack = new ArrayDeque<>();

    /** Commands that were undone; the most recently undone is on top. */
    private final Deque<Command> redoStack = new ArrayDeque<>();

    /** Style for the next shape drawn. */
    private final ObjectProperty<DrawingStyle> currentStyle =
            new SimpleObjectProperty<>(new DrawingStyle(Color.BLACK));

    /** How far each paste is shifted, so pasted shapes don't sit exactly on top. */
    private static final double PASTE_OFFSET = 10;

    /** The shape picked by the Select tool, or null. Always a shape on the canvas. */
    private Shape selected;

    /** The last copied or cut shape, or null. Never itself on the canvas. */
    private Shape clipboard;

    /** Adds a new shape on top of the drawing. Can be undone. */
    public void addShape(Shape shape) {
        selected = shape.autoSelectAfterCreation() ? shape : null;
        run(new AddShapeCommand(shapes, shape));
    }

    /** Removes a shape from anywhere in the drawing. Can be undone. */
    public void removeShape(Shape shape) {
        if (!shapes.contains(shape)) {
            return;
        }
        run(new RemoveShapeCommand(shapes, shape));
    }

    /** Replace an edited shape in its current layer; one undo restores it. */
    public void replaceShape(Shape original, Shape replacement) {
        if (!shapes.contains(original) || original == replacement) { return; }
        if (selected == original) { selected = replacement; }
        run(new ReplaceShapeCommand(shapes, original, replacement));
    }

    /** Apply one eraser stroke to several layers as one undoable action. */
    public void replaceShapes(Map<Shape, Shape> replacements) {
        List<Command> commands = new ArrayList<>();
        for (Shape shape : shapes) {
            if (!replacements.containsKey(shape)) { continue; }
            Shape replacement = replacements.get(shape);
            commands.add(replacement == null ? new RemoveShapeCommand(shapes, shape)
                    : new ReplaceShapeCommand(shapes, shape, replacement));
            if (selected == shape) { selected = replacement; }
        }
        if (!commands.isEmpty()) { run(new CompoundCommand(commands)); }
    }

    /** Reverses the most recent command and keeps it so it can be redone. */
    public void undo() {
        if (undoStack.isEmpty()) {
            return;
        }
        Command command = undoStack.pop();
        command.undo();
        redoStack.push(command);
        notifyChanged();
    }

    /** Re-applies the most recently undone command. */
    public void redo() {
        if (redoStack.isEmpty()) {
            return;
        }
        Command command = redoStack.pop();
        command.execute();
        undoStack.push(command);
        notifyChanged();
    }

    /** Removes every shape. This is final: it cannot be undone. */
    public void clear() {
        shapes.clear();
        undoStack.clear();
        redoStack.clear();
        notifyChanged();
    }

    /** The topmost shape under point, or null if there is none. */
    public Shape shapeAt(Point point) {
        for (int i = shapes.size() - 1; i >= 0; i--) {
            if (shapes.get(i).contains(point)) {
                return shapes.get(i);
            }
        }
        return null;
    }

    /** Selects a shape on the canvas; null clears the selection. */
    public void select(Shape shape) {
        if (shape != null && !shapes.contains(shape)) {
            return;
        }
        if (shape == selected) {
            return;
        }
        selected = shape;
        notifyChanged();
    }

    /** The selected shape, or null. */
    public Shape getSelected() {
        return selected;
    }

    /** Copies the selected shape to the clipboard. Changes nothing on the canvas. */
    public void copySelected() {
        if (selected == null) {
            return;
        }
        clipboard = selected.copy(0, 0);
        notifyChanged();
    }

    /** Copies the selected shape, then removes it from the canvas. Can be undone. */
    public void cutSelected() {
        if (selected == null) {
            return;
        }
        clipboard = selected.copy(0, 0);
        removeShape(selected);
    }

    /**
     * Adds a new copy of the clipboard, shifted down-right, and selects it. Can be undone.
     * Each paste shifts a little further, so repeated pastes fan out instead of stacking.
     */
    public void paste() {
        if (clipboard == null) {
            return;
        }
        clipboard = clipboard.copy(PASTE_OFFSET, PASTE_OFFSET);
        Shape pasted = clipboard.copy(0, 0);
        addShape(pasted);
        select(pasted);
    }

    /** True when a shape is selected, so Cut and Copy have something to act on. */
    public boolean hasSelection() {
        return selected != null;
    }

    /** True when something has been copied or cut. */
    public boolean canPaste() {
        return clipboard != null;
    }

    /** True when there is a command to undo. */
    public boolean canUndo() {
        return !undoStack.isEmpty();
    }

    /** True when there is an undone command to bring back. */
    public boolean canRedo() {
        return !redoStack.isEmpty();
    }

    /** True when there is something on the canvas to clear. */
    public boolean canClear() {
        return !shapes.isEmpty();
    }

    /** Read-only view, in drawing order (oldest first). */
    public List<Shape> getShapes() {
        return Collections.unmodifiableList(shapes);
    }

    public DrawingStyle getCurrentStyle() {
        return currentStyle.get();
    }

    public void setCurrentStyle(DrawingStyle style) {
        currentStyle.set(Objects.requireNonNull(style));
    }

    public ReadOnlyObjectProperty<DrawingStyle> currentStyleProperty() { return currentStyle; }

    /** Runs a new command. Doing something new discards the redo history. */
    private void run(Command command) {
        command.execute();
        undoStack.push(command);
        redoStack.clear();
        notifyChanged();
    }

    private void notifyChanged() {
        // Undo, redo, cut and clear can remove the selected shape; drop a stale selection.
        if (selected != null && !shapes.contains(selected)) {
            selected = null;
        }
        this.setChanged();
        this.notifyObservers();
    }

    /** Moves the selected shape by dx, dy. Can be undone. */
    public void moveSelected(double dx, double dy) {
        if (selected == null || (dx == 0 && dy == 0)) {
            return;
        }
        Shape moved = selected.copy(dx, dy);
        Command command = new ReplaceShapeCommand(shapes, selected, moved);
        selected = moved;
        run(command);
    }

}
