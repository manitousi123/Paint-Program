package cs.utoronto.utm.assignment2.paint;

import javafx.scene.Cursor;

/**
 * The 8 resize handles around a box, going clockwise from top left.
 * Used by both SelectionOverlay and TextBoxEditor.
 * dx/dy: -1 is the left/top edge, 0 is the middle, 1 is the right/bottom edge.
 */
enum ResizeHandle {
    NW(-1, -1, Cursor.NW_RESIZE), N(0, -1, Cursor.N_RESIZE), NE(1, -1, Cursor.NE_RESIZE),
    E(1, 0, Cursor.E_RESIZE), SE(1, 1, Cursor.SE_RESIZE), S(0, 1, Cursor.S_RESIZE),
    SW(-1, 1, Cursor.SW_RESIZE), W(-1, 0, Cursor.W_RESIZE);

    /** Handle size in pixels. */
    static final double SIZE = 8;

    final int dx, dy;
    final Cursor cursor;

    ResizeHandle(int dx, int dy, Cursor cursor) {
        this.dx = dx;
        this.dy = dy;
        this.cursor = cursor;
    }

    /** True for the 4 corners. */
    boolean isCorner() { return dx != 0 && dy != 0; }
}
