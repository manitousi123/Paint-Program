package cs.utoronto.utm.assignment2.paint;

import javafx.application.Platform;
import javafx.geometry.Bounds;
import javafx.geometry.Point2D;
import javafx.scene.input.KeyCode;
import javafx.scene.control.TextArea;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Region;
import javafx.scene.paint.Color;
import javafx.scene.transform.Affine;

/** The live editor and eight resize handles, separate from saved artwork. */
public class TextBoxEditor extends Pane {
    private static final String ACCENT = "#2766b3";

    private final TextTool tool;
    private final PaintPanel panel;
    private final TextArea area = new TextArea();
    private final Region frame = new Region();
    private final Region[] handles = new Region[ResizeHandle.values().length];
    /** Where the box and mouse were when the resize started. */
    private Bounds resizeStart;
    private Point2D pointerStart;
    /** Prevents loading a draft from being treated as a user's text edit. */
    private boolean updating;

    public TextBoxEditor(TextTool tool, PaintPanel panel) {
        this.tool = tool;
        this.panel = panel;
        setManaged(false);
        setPickOnBounds(false);
        setId("textBoxEditor");
        frame.setManaged(false);
        frame.setMouseTransparent(true);
        frame.setStyle(frameStyle(null));
        area.setManaged(false);
        area.setWrapText(true);
        area.getStyleClass().add("box-text");
        area.setId("inlineTextArea");
        area.setAccessibleText("Text box content");
        area.setAccessibleHelp("Type your text. Use the toolbar to format it. Control Enter finishes; Escape cancels.");
        area.textProperty().addListener((observable, previous, text) -> {
            if (!updating) { tool.setText(text); }
        });
        area.addEventFilter(javafx.scene.input.KeyEvent.KEY_PRESSED, event -> {
            if (event.getCode() == KeyCode.ESCAPE) {
                tool.cancel(); panel.requestFocus(); event.consume();
            } else if (event.getCode() == KeyCode.ENTER && event.isShortcutDown()) {
                tool.commit(); panel.requestFocus(); event.consume();
            }
        });
        getChildren().addAll(frame, area);
        for (ResizeHandle h : ResizeHandle.values()) {
            Region handle = new Region();
            handle.setManaged(false);
            handle.setId("textResize" + h.name());
            handle.setStyle("-fx-background-color: white; -fx-border-color: " + ACCENT + ";");
            handle.setCursor(h.cursor);
            handle.setOnMousePressed(event -> {
                if (tool.getDraft() == null) { return; }
                resizeStart = tool.getDraft().getBounds();
                pointerStart = sceneToLocal(event.getSceneX(), event.getSceneY());
                event.consume();
            });
            handle.setOnMouseDragged(event -> {
                if (resizeStart == null) { return; }
                Point2D now = sceneToLocal(event.getSceneX(), event.getSceneY());
                double dx = now.getX() - pointerStart.getX(), dy = now.getY() - pointerStart.getY();
                double left = resizeStart.getMinX(), top = resizeStart.getMinY();
                double right = resizeStart.getMaxX(), bottom = resizeStart.getMaxY();
                var bounds = panel.getDrawingBounds();
                // only move the edges this handle is on
                if (h.dx < 0) { left = Math.max(bounds.getMinX(), Math.min(right - TextTool.MIN_BOX_WIDTH, left + dx)); }
                if (h.dx > 0) { right = Math.min(bounds.getMaxX(), Math.max(left + TextTool.MIN_BOX_WIDTH, right + dx)); }
                if (h.dy < 0) { top = Math.max(bounds.getMinY(), Math.min(bottom - TextTool.MIN_BOX_HEIGHT, top + dy)); }
                if (h.dy > 0) { bottom = Math.min(bounds.getMaxY(), Math.max(top + TextTool.MIN_BOX_HEIGHT, bottom + dy)); }
                tool.resizeBox(left, top, right - left, bottom - top);
                event.consume();
            });
            handle.setOnMouseReleased(event -> {
                resizeStart = null; requestEditorFocus(); event.consume();
            });
            handles[h.ordinal()] = handle;
            getChildren().add(handle);
        }
        tool.draftProperty().addListener(observable -> refresh());
        tool.editingProperty().addListener(observable -> {
            refresh();
            if (tool.isEditing()) { requestEditorFocus(); }
        });
        panel.widthProperty().addListener(observable -> refresh());
        panel.heightProperty().addListener(observable -> refresh());
        refresh();
    }

    public TextArea getTextArea() { return area; }

    public void requestEditorFocus() {
        Platform.runLater(() -> { if (tool.isEditing()) { area.requestFocus(); } });
    }

    /** Updates the live editor from the draft, keeping native typing history within each session. */
    private void refresh() {
        resize(panel.getDrawingWidth(), panel.getDrawingHeight());
        // Apply the box's saved transform before the paper origin and zoom.
        Affine transform = new Affine();
        transform.appendScale(panel.getZoom(), panel.getZoom());
        transform.appendTranslation(-panel.getDrawingBounds().getMinX(), -panel.getDrawingBounds().getMinY());
        transform.append(tool.getDraftTransform());
        getTransforms().setAll(transform);
        TextShape draft = tool.getDraft();
        setVisible(draft != null);
        updating = true;
        String text = draft == null ? "" : draft.getText();
        // Preserve the caret and Undo while typing. Ending a session resets history,
        // even if the text is already empty, so it cannot carry over to another box.
        if (draft == null || !area.getText().equals(text)) {
            area.setText(text);
            area.positionCaret(text.length());
        }
        updating = false;
        if (draft == null) { return; }
        TextFormat format = draft.getFormat();
        area.setFont(format.getFont());
        area.setStyle("-fx-text-fill: " + cssColour(draft.getStyle().getColor()) + ";");
        area.getStyleClass().removeAll("text-underlined", "text-struck", "text-centred", "text-right");
        if (format.isUnderline()) { area.getStyleClass().add("text-underlined"); }
        if (format.isStrikethrough()) { area.getStyleClass().add("text-struck"); }
        switch (format.getAlignment()) {
            case CENTER -> area.getStyleClass().add("text-centred");
            case RIGHT -> area.getStyleClass().add("text-right");
            default -> {}
        }
        Bounds b = draft.getBounds();
        double padding = TextShape.PADDING, half = ResizeHandle.SIZE / 2;
        area.resizeRelocate(b.getMinX() + padding, b.getMinY() + padding,
                Math.max(1, b.getWidth() - 2 * padding), Math.max(1, b.getHeight() - 2 * padding));
        frame.resizeRelocate(b.getMinX(), b.getMinY(), b.getWidth(), b.getHeight());
        for (ResizeHandle h : ResizeHandle.values()) {
            handles[h.ordinal()].resizeRelocate(b.getMinX() + (h.dx + 1) * b.getWidth() / 2 - half,
                    b.getMinY() + (h.dy + 1) * b.getHeight() / 2 - half, ResizeHandle.SIZE, ResizeHandle.SIZE);
        }
        frame.setStyle(frameStyle(draft.getFormat().getBackground()));
    }

    private static String frameStyle(Color background) {
        return "-fx-border-color: " + ACCENT + "; -fx-border-style: dashed; -fx-border-width: 1;"
                + "-fx-background-color: " + cssColour(background) + ";";
    }

    private static String cssColour(Color colour) {
        if (colour == null) { return "transparent"; }
        return "rgba(" + (int)(colour.getRed() * 255) + "," + (int)(colour.getGreen() * 255)
                + "," + (int)(colour.getBlue() * 255) + "," + colour.getOpacity() + ")";
    }
}
