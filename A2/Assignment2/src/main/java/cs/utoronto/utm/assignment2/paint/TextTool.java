package cs.utoronto.utm.assignment2.paint;

import javafx.beans.property.*;
import javafx.scene.paint.Color;
import javafx.scene.transform.Affine;
import javafx.geometry.Rectangle2D;

/**
 * A text box editing session. One set of formatting applies to the whole box.
 * Click to make a text box (or drag to size it), or click an existing one to edit it.
 * commit() saves it to the model, cancel() throws it away.
 */
public class TextTool implements DrawingTool {
    /** Smallest a text box can be. */
    public static final double MIN_BOX_WIDTH = 64, MIN_BOX_HEIGHT = 40;
    /** Size of a new box when you just click. */
    private static final double NEW_BOX_WIDTH = 220, NEW_BOX_HEIGHT = 100;
    /** How far you have to drag before it resizes the new box. */
    private static final double DRAG_THRESHOLD = 6;

    private final PaintModel model;
    /** Unsaved box shown by TextBoxEditor; commit() adds or replaces the saved artwork. */
    private final ObjectProperty<TextShape> draft = new SimpleObjectProperty<>();
    private final ObjectProperty<TextFormat> format = new SimpleObjectProperty<>(TextFormat.defaultFormat());
    /** True while Text is the active tool, so its formatting bar should be visible. */
    private final BooleanProperty selected = new SimpleBooleanProperty();
    /** True after box placement, while the TextArea accepts text edits. */
    private final BooleanProperty editing = new SimpleBooleanProperty();
    private final ObjectProperty<DrawingStyle> style = new SimpleObjectProperty<>(new DrawingStyle(Color.BLACK));
    /** Saved shape hidden during editing; commit replaces it and cancel reveals it. Null for a new box. */
    private Shape original;
    /** Put back on the text when it's saved, so rotated boxes stay that way. */
    private Affine draftTransform = new Affine();
    private Point anchor;
    private double areaWidth = PaintPanel.INITIAL_SIZE, areaHeight = PaintPanel.INITIAL_SIZE;
    private double areaMinX, areaMinY;

    public TextTool(PaintModel model) {
        this.model = model;
        model.addObserver((observable, argument) -> {
            if (original != null && !model.getShapes().contains(original)) { cancel(); }
        });
    }

    public TextShape getDraft() { return draft.get(); }
    public ReadOnlyObjectProperty<TextShape> draftProperty() { return draft; }
    public TextFormat getFormat() { return format.get(); }
    public ReadOnlyObjectProperty<TextFormat> formatProperty() { return format; }
    public ReadOnlyBooleanProperty selectedProperty() { return selected; }
    public ReadOnlyBooleanProperty editingProperty() { return editing; }
    public boolean isEditing() { return editing.get(); }
    /** The TextShape inside a transformed shape, or null if it's not text. */
    public static TextShape textSource(Shape shape) {
        Shape source = TransformedShape.sourceOf(shape);
        return source instanceof TextShape text ? text : null;
    }
    public Affine getDraftTransform() { return new Affine(draftTransform); }
    public String getText() { return draft.get() == null ? "" : draft.get().getText(); }
    public DrawingStyle getDrawingStyle() { return style.get(); }
    public ReadOnlyObjectProperty<DrawingStyle> styleProperty() { return style; }

    public void setSelected(boolean value) {
        if (!value) { commit(); }
        selected.set(value);
    }

    /** Applies the format to the whole box and future boxes. */
    public void setFormat(TextFormat value) {
        format.set(value);
        if (draft.get() != null) { draft.set(draft.get().withFormat(value, getDrawingStyle())); }
    }

    /** Applies an independent text colour to the whole box and future boxes. */
    public void setColour(Color value) {
        style.set(new DrawingStyle(value));
        if (draft.get() != null) { draft.set(draft.get().withFormat(getFormat(), getDrawingStyle())); }
    }

    /** Receives the plain text entered in the JavaFX TextArea. */
    public void setText(String value) {
        if (draft.get() != null) { draft.set(draft.get().withText(value)); }
    }

    /** Moves and resizes the box but keeps it on the paper. */
    public void resizeBox(double x, double y, double width, double height) {
        if (draft.get() == null) { return; }
        double w = Math.max(MIN_BOX_WIDTH, Math.min(areaWidth, width));
        double h = Math.max(MIN_BOX_HEIGHT, Math.min(areaHeight, height));
        x = Math.max(areaMinX, Math.min(areaMinX + areaWidth - w, x));
        y = Math.max(areaMinY, Math.min(areaMinY + areaHeight - h, y));
        draft.set(draft.get().withBounds(x, y, w, h));
    }
    @Override
    public void drawingAreaChanged(double width, double height) {
        drawingAreaChanged(new Rectangle2D(0, 0, width, height));
    }
    @Override
    public void drawingAreaChanged(Rectangle2D bounds) {
        areaMinX = bounds.getMinX(); areaMinY = bounds.getMinY();
        areaWidth = bounds.getWidth(); areaHeight = bounds.getHeight();
    }

    @Override
    public void mousePressed(Point point) {
        commit();
        Shape hit = model.shapeAt(point);
        TextShape text = textSource(hit);
        model.select(null);
        if (text != null) {
            original = hit;
            draftTransform = TransformedShape.transformOf(hit);
            style.set(text.getStyle());
            format.set(text.getFormat());
            draft.set(text);
            var bounds = text.getBounds();
            resizeBox(bounds.getMinX(), bounds.getMinY(), bounds.getWidth(), bounds.getHeight());
        } else {
            original = null;
            draftTransform = new Affine();
            draft.set(new TextShape(point, "", NEW_BOX_WIDTH, NEW_BOX_HEIGHT, format.get(), getDrawingStyle()));
            resizeBox(point.x, point.y, NEW_BOX_WIDTH, NEW_BOX_HEIGHT);
        }
        anchor = point;
    }
    @Override
    public void mouseDragged(Point point) {
        if (draft.get() == null || anchor == null || original != null || editing.get()) { return; }
        if (Math.abs(point.x - anchor.x) > DRAG_THRESHOLD || Math.abs(point.y - anchor.y) > DRAG_THRESHOLD) {
            resizeBox(Math.min(anchor.x, point.x), Math.min(anchor.y, point.y),
                    Math.abs(point.x - anchor.x), Math.abs(point.y - anchor.y));
        }
    }
    @Override
    public void mouseReleased(Point point) {
        if (draft.get() == null) { return; }
        mouseDragged(point); anchor = null; editing.set(true);
    }
    @Override
    public boolean hidesShape(Shape shape) { return draft.get() != null && shape == original; }

    /** Saves the text box to the model. A blank box gets removed. */
    public void commit() {
        TextShape completed = draft.get();
        Shape previous = original;
        Affine transform = draftTransform;
        cancel();
        if (completed == null) { return; }
        Shape saved = transform.isIdentity() ? completed : new TransformedShape(completed, transform);
        if (previous != null && completed == textSource(previous)) {
            model.select(previous);
        } else if (completed.getText().isBlank()) {
            if (previous != null) { model.removeShape(previous); }
        } else if (previous != null) {
            model.replaceShape(previous, saved); model.select(saved);
        } else { model.addShape(saved); }
    }
    @Override
    public void cancel() {
        original = null; anchor = null;
        editing.set(false); draft.set(null);
        draftTransform = new Affine();
    }
}
