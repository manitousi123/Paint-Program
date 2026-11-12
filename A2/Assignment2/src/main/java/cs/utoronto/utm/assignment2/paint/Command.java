package cs.utoronto.utm.assignment2.paint;

/**
 * One undoable change to the drawing.
 * undo() must exactly reverse execute(), so redo can simply call execute() again.
 */
public interface Command {
    void execute();

    void undo();
}