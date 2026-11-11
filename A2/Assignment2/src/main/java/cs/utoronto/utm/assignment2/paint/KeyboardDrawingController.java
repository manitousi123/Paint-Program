package cs.utoronto.utm.assignment2.paint;
import javafx.beans.property.ReadOnlyStringProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.scene.canvas.Canvas;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.paint.Color;
/** Converts keyboard gestures to the same tool input used by the mouse. */
public class KeyboardDrawingController {
    private final PaintPanel panel;
    private final Canvas cursorCanvas = new Canvas();
    private final StringProperty status = new SimpleStringProperty();
    private double x = 150;
    private double y = 150;
    private boolean enabled;
    private boolean drawing;
    private boolean activationHeld;
    public KeyboardDrawingController(PaintPanel panel) {
        this.panel = panel;
        cursorCanvas.setMouseTransparent(true);
        panel.setOnKeyPressed(this::keyPressed);
        panel.setOnKeyReleased(event -> {
            if (event.getCode() == KeyCode.ENTER || event.getCode() == KeyCode.SPACE) {
                activationHeld = false;
            }
        });
        panel.focusedProperty().addListener((observable, oldValue, focused) -> {
            if (!focused) { cancelStroke(); }
            refreshCursor();
        });
        panel.widthProperty().addListener(observable -> refreshCursor());
        panel.heightProperty().addListener(observable -> refreshCursor());
        refreshCursor();
    }
    public Canvas getCursorCanvas() { return cursorCanvas; }
    public ReadOnlyStringProperty statusProperty() { return status; }
    public boolean isEnabled() { return enabled; }
    public Point getCursorPosition() { return new Point(x, y); }
    public void setEnabled(boolean enabled) {
        cancelStroke();
        this.enabled = enabled;
        if (enabled) { panel.requestFocus(); }
        refreshCursor();
    }
    public void cancelStroke() {
        if (drawing) {
            drawing = false;
            panel.cancelDrawing();
        }
        activationHeld = false;
        refreshCursor();
    }
    private void keyPressed(KeyEvent event) {
        if (!enabled || event.isControlDown() || event.isAltDown() || event.isMetaDown()) { return; }
        double step = event.isShiftDown() ? 10 : 1;
        switch (event.getCode()) {
            case LEFT -> x = Math.max(0, x - step);
            case RIGHT -> x = Math.min(panel.getDrawingWidth() - 1, x + step);
            case UP -> y = Math.max(0, y - step);
            case DOWN -> y = Math.min(panel.getDrawingHeight() - 1, y + step);
            case ENTER, SPACE -> {
                if (!activationHeld) {
                    activationHeld = true;
                    if (drawing) {
                        drawing = false;
                        panel.finishDrawing(new Point(x, y));
                    } else {
                        drawing = true;
                        panel.startDrawing(new Point(x, y));
                    }
                }
                refreshCursor();
                event.consume();
                return;
            }
            case ESCAPE -> {
                cancelStroke();
                event.consume();
                return;
            }
            default -> { return; }
        }
        if (drawing) { panel.continueDrawing(new Point(x, y)); }
        refreshCursor();
        event.consume();
    }
    private void refreshCursor() {
        cursorCanvas.setWidth(panel.getWidth());
        cursorCanvas.setHeight(panel.getHeight());
        var graphics = cursorCanvas.getGraphicsContext2D();
        graphics.clearRect(0, 0, cursorCanvas.getWidth(), cursorCanvas.getHeight());
        if (enabled && panel.isFocused()) {
            double screenX = x * panel.getZoom();
            double screenY = y * panel.getZoom();
            graphics.setStroke(Color.BLACK);
            graphics.setLineWidth(4);
            graphics.strokeLine(screenX - 8, screenY, screenX + 8, screenY);
            graphics.strokeLine(screenX, screenY - 8, screenX, screenY + 8);
            graphics.setStroke(Color.WHITE);
            graphics.setLineWidth(2);
            graphics.strokeLine(screenX - 8, screenY, screenX + 8, screenY);
            graphics.strokeLine(screenX, screenY - 8, screenX, screenY + 8);
        }
        status.set(!enabled ? "Keyboard drawing off"
                : "Cursor: " + (int) x + ", " + (int) y + (drawing ? " - drawing" : " - ready"));
    }
}
