package cs.utoronto.utm.assignment2.paint;

import javafx.beans.property.*;
import javafx.scene.paint.Color;
import javafx.scene.transform.Affine;
import javafx.geometry.Rectangle2D;
import java.util.ArrayDeque;
import java.util.Deque;

/**
 * A text editing session with character formatting and its own temporary history.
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
    private final ObjectProperty<TextShape> draft = new SimpleObjectProperty<>();
    private final ObjectProperty<TextFormat> format = new SimpleObjectProperty<>(TextFormat.defaultFormat());
    private final BooleanProperty selected = new SimpleBooleanProperty();
    private final BooleanProperty editing = new SimpleBooleanProperty();
    private final IntegerProperty caret = new SimpleIntegerProperty();
    private final IntegerProperty anchorIndex = new SimpleIntegerProperty();
    private final ReadOnlyStringWrapper selectedText = new ReadOnlyStringWrapper("");
    private final Deque<Edit> undo = new ArrayDeque<>(), redo = new ArrayDeque<>();
    private record Edit(TextShape shape, int anchor, int caret) {}
    /** The shape being edited, null if it's a new box. */
    private Shape original;
    /** Put back on the text when it's saved, so rotated/erased boxes stay that way. */
    private ErasedShape draftMask;
    private Affine draftTransform = new Affine();
    private Point anchor;
    private Color textColour = Color.BLACK;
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
    /** The TextShape inside a transformed/erased shape, or null if it's not text. */
    public static TextShape textSource(Shape shape) {
        Shape source = TransformedShape.sourceOf(shape);
        if (source instanceof ErasedShape erased) { source = erased.getSource(); }
        return source instanceof TextShape text ? text : null;
    }
    public Affine getDraftTransform() { return new Affine(draftTransform); }
    public int getCaret() { return caret.get(); }
    public int getAnchor() { return anchorIndex.get(); }
    public ReadOnlyIntegerProperty caretProperty() { return caret; }
    public ReadOnlyIntegerProperty anchorProperty() { return anchorIndex; }
    public ReadOnlyStringProperty selectedTextProperty() { return selectedText.getReadOnlyProperty(); }
    public String getSelectedText() { return selectedText.get(); }
    public String getText() { return draft.get() == null ? "" : draft.get().getText(); }
    public boolean canUndoEdit() { return !undo.isEmpty(); }
    public boolean canRedoEdit() { return !redo.isEmpty(); }
    public DrawingStyle getDrawingStyle() {
        return new DrawingStyle(textColour);
    }

    public void setSelected(boolean value) {
        if (!value) { commit(); }
        selected.set(value);
    }

    /** Changes the format for new typing, or the selected text if there is some. */
    public void setFormat(TextFormat value) {
        TextFormat previous = format.get();
        format.set(value);
        if (draft.get() == null) { return; }
        saveEdit();
        TextShape next = draft.get();
        if (getSelectedText().length() > 0) {
            StyledText changed = next.getDocument().format(Math.min(getAnchor(), getCaret()),
                    Math.max(getAnchor(), getCaret()), run -> new TextRun(run.text(),
                            run.format().changedFrom(previous, value), run.style()));
            next = next.withDocument(changed);
        }
        // Alignment and background are properties of the text box, rather than characters.
        draft.set(next.withFormat(value, getDrawingStyle()));
    }

    /** Changes the text colour for new typing and the selected text. */
    public void setColour(Color value) {
        textColour = value;
        TextFormat current = format.get();
        format.set(new TextFormat(current.getFont(), current.isUnderline(), current.isStrikethrough(),
                current.getAlignment(), current.getBackground()));
        if (draft.get() == null || getSelectedText().isEmpty()) { return; }
        saveEdit();
        StyledText changed = draft.get().getDocument().format(Math.min(getAnchor(), getCaret()),
                Math.max(getAnchor(), getCaret()), run -> new TextRun(run.text(), run.format(),
                        new DrawingStyle(value)));
        draft.set(draft.get().withDocument(changed));
    }

    public void selectRange(int anchor, int position) { selectRange(anchor, position, true); }
    private void selectRange(int anchor, int position, boolean loadFormat) {
        int length = getText().length();
        int a = Math.max(0, Math.min(length, anchor)), c = Math.max(0, Math.min(length, position));
        selectedText.set(getText().substring(Math.min(a, c), Math.max(a, c)));
        anchorIndex.set(a);
        caret.set(c);
        if (loadFormat && draft.get() != null) {
            TextRun run = draft.get().getDocument().runAt(a == c ? Math.max(0, c - 1) : Math.min(a, c));
            if (run != null) {
                textColour = run.style().getColor();
                TextFormat box = draft.get().getFormat(), character = run.format();
                format.set(new TextFormat(character.getFont(), character.isUnderline(),
                        character.isStrikethrough(), box.getAlignment(), box.getBackground()));
            }
        }
    }

    /** Types value over the selected text. */
    public void replaceSelection(String value) {
        if (draft.get() == null) { return; }
        saveEdit();
        int start = Math.min(getAnchor(), getCaret()), end = Math.max(getAnchor(), getCaret());
        StyledText changed = draft.get().getDocument().replace(start, end, value, getFormat(), getDrawingStyle());
        draft.set(draft.get().withDocument(changed));
        selectRange(start + value.length(), start + value.length(), false);
    }

    private void saveEdit() {
        undo.push(new Edit(draft.get(), getAnchor(), getCaret()));
        redo.clear();
    }
    private void restore(Deque<Edit> from, Deque<Edit> to) {
        if (from.isEmpty() || draft.get() == null) { return; }
        to.push(new Edit(draft.get(), getAnchor(), getCaret()));
        Edit edit = from.pop();
        draft.set(edit.shape());
        selectRange(edit.anchor(), edit.caret());
    }
    public void undoEdit() { restore(undo, redo); }
    public void redoEdit() { restore(redo, undo); }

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
        Shape source = TransformedShape.sourceOf(hit);
        TextShape text = textSource(hit);
        model.select(null);
        if (text != null) {
            original = hit;
            draftMask = source instanceof ErasedShape erased ? erased : null;
            draftTransform = TransformedShape.transformOf(hit);
            textColour = text.getStyle().getColor();
            format.set(text.getFormat());
            draft.set(text);
            var bounds = text.getBounds();
            resizeBox(bounds.getMinX(), bounds.getMinY(), bounds.getWidth(), bounds.getHeight());
        } else {
            original = null;
            draftMask = null;
            draftTransform = new Affine();
            draft.set(new TextShape(point, "", NEW_BOX_WIDTH, NEW_BOX_HEIGHT, format.get(), getDrawingStyle()));
            resizeBox(point.x, point.y, NEW_BOX_WIDTH, NEW_BOX_HEIGHT);
        }
        undo.clear(); redo.clear();
        selectRange(getText().length(), getText().length());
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
        ErasedShape mask = draftMask;
        cancel();
        if (completed == null) { return; }
        Shape content = mask == null ? completed : mask.withSource(completed);
        Shape saved = transform.isIdentity() ? content : new TransformedShape(content, transform);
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
        draftMask = null;
        undo.clear(); redo.clear();
        editing.set(false); draft.set(null);
        draftTransform = new Affine();
        selectedText.set(""); anchorIndex.set(0); caret.set(0);
    }
}
