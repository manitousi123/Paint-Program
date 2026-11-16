package cs.utoronto.utm.assignment2.paint;

import javafx.application.Platform;
import javafx.geometry.Bounds;
import javafx.geometry.Point2D;
import javafx.scene.Cursor;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Region;
import javafx.scene.paint.Color;
import javafx.scene.transform.Affine;

/** The live editor and eight resize handles, separate from saved artwork. */
public class TextBoxEditor extends Pane {
    private final TextTool tool;
    private final PaintPanel panel;
    private final RichTextEditor area;
    private final Region frame = new Region();
    private final Region[] handles = new Region[8];
    private final int[] horizontal = {-1, 0, 1, 1, 1, 0, -1, -1};
    private final int[] vertical = {-1, -1, -1, 0, 1, 1, 1, 0};
    private Bounds resizeStart;
    private Point2D pointerStart;

    public TextBoxEditor(TextTool tool, PaintPanel panel) {
        this.tool = tool;
        this.panel = panel;
        this.area = new RichTextEditor(tool);
        setManaged(false);
        setPickOnBounds(false);
        setId("textBoxEditor");
        frame.setManaged(false);
        frame.setMouseTransparent(true);
        frame.setStyle("-fx-border-color: #2766b3; -fx-border-style: dashed; -fx-border-width: 1;");
        area.setManaged(false);
        area.setId("inlineTextArea");
        area.setAccessibleText("Text box content");
        area.setAccessibleHelp("Type your text. Use the toolbar to format it. Control Enter finishes; Escape cancels.");
        area.addEventFilter(javafx.scene.input.KeyEvent.KEY_PRESSED, event -> {
            if (event.getCode() == KeyCode.ESCAPE) {
                tool.cancel(); panel.requestFocus(); event.consume();
            } else if (event.getCode() == KeyCode.ENTER && event.isShortcutDown()) {
                tool.commit(); panel.requestFocus(); event.consume();
            }
        });
        getChildren().addAll(frame, area);
        String[] names = {"NW", "N", "NE", "E", "SE", "S", "SW", "W"};
        Cursor[] cursors = {Cursor.NW_RESIZE, Cursor.N_RESIZE, Cursor.NE_RESIZE, Cursor.E_RESIZE,
                Cursor.SE_RESIZE, Cursor.S_RESIZE, Cursor.SW_RESIZE, Cursor.W_RESIZE};
        for (int i = 0; i < handles.length; i++) {
            final int index = i;
            Region handle = new Region();
            handle.setManaged(false);
            handle.setId("textResize" + names[i]);
            handle.setStyle("-fx-background-color: white; -fx-border-color: #2766b3;");
            handle.setCursor(cursors[i]);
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
                if (horizontal[index] < 0) { left = Math.max(bounds.getMinX(), Math.min(right - 64, left + dx)); }
                if (horizontal[index] > 0) { right = Math.min(bounds.getMaxX(), Math.max(left + 64, right + dx)); }
                if (vertical[index] < 0) { top = Math.max(bounds.getMinY(), Math.min(bottom - 40, top + dy)); }
                if (vertical[index] > 0) { bottom = Math.min(bounds.getMaxY(), Math.max(top + 40, bottom + dy)); }
                tool.resizeBox(left, top, right - left, bottom - top);
                event.consume();
            });
            handle.setOnMouseReleased(event -> {
                resizeStart = null; requestEditorFocus(); event.consume();
            });
            handles[i] = handle;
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

    public RichTextEditor getTextArea() { return area; }
    public void requestEditorFocus() {
        Platform.runLater(() -> { if (tool.isEditing()) { area.requestFocus(); } });
    }

    private void refresh() {
        resize(panel.getDrawingWidth(), panel.getDrawingHeight());
        Affine transform = new Affine();
        transform.appendScale(panel.getZoom(), panel.getZoom());
        transform.appendTranslation(-panel.getDrawingBounds().getMinX(), -panel.getDrawingBounds().getMinY());
        transform.append(tool.getDraftTransform());
        getTransforms().setAll(transform);
        TextShape draft = tool.getDraft();
        setVisible(draft != null);
        if (draft == null) { return; }
        Bounds b = draft.getBounds();
        area.resizeRelocate(b.getMinX() + 4, b.getMinY() + 4,
                Math.max(1, b.getWidth() - 8), Math.max(1, b.getHeight() - 8));
        frame.resizeRelocate(b.getMinX(), b.getMinY(), b.getWidth(), b.getHeight());
        for (int i = 0; i < handles.length; i++) {
            handles[i].resizeRelocate(b.getMinX() + (horizontal[i] + 1) * b.getWidth() / 2 - 4,
                    b.getMinY() + (vertical[i] + 1) * b.getHeight() / 2 - 4, 8, 8);
        }
        TextFormat f = draft.getFormat();
        frame.setStyle("-fx-border-color: #2766b3; -fx-border-style: dashed; -fx-border-width: 1;"
                + "-fx-background-color: " + cssColour(f.getBackground()) + ";");

    }

    private String cssColour(Color colour) {
        if (colour == null) { return "transparent"; }
        return "rgba(" + (int)(colour.getRed() * 255) + "," + (int)(colour.getGreen() * 255)
                + "," + (int)(colour.getBlue() * 255) + "," + colour.getOpacity() + ")";
    }
}
