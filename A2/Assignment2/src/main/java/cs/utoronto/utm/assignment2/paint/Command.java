package cs.utoronto.utm.assignment2.paint;

/**
 * One undoable change to the drawing.
 * undo() must exactly reverse execute(), so redo can simply call execute() again.
 */
public interface Command {
    /** Applies the change for the first time, or reapplies it after undo(). */
    void execute();

    /** Reverses execute(); call only while this command's change is applied. */
    void undo();
}
