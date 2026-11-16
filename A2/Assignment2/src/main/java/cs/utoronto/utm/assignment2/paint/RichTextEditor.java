package cs.utoronto.utm.assignment2.paint;

import javafx.beans.property.ReadOnlyStringProperty;
import javafx.geometry.Point2D;
import javafx.scene.AccessibleRole;
import javafx.scene.Cursor;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Path;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;

/**
 * Direct text entry and selection, laid out with JavaFX TextFlow.
 * We used this instead of a TextArea since TextArea can't do different fonts/colours.
 */
public class RichTextEditor extends Pane {
    private final TextTool tool;
    private final TextFlow flow = new TextFlow();
    private final Path highlight = new Path(), caret = new Path();
    private final Rectangle clip = new Rectangle();
    /** How far the text is scrolled when it doesn't fit. */
    private double scrollY;

    public RichTextEditor(TextTool tool) {
        this.tool = tool;
        setId("inlineTextArea");
        setFocusTraversable(true);
        setPickOnBounds(true);
        setCursor(Cursor.TEXT);
        setAccessibleRole(AccessibleRole.TEXT_AREA);
        setAccessibleText("Text box content");
        setClip(clip);
        flow.setManaged(false);
        highlight.setManaged(false); highlight.setMouseTransparent(true);
        highlight.setFill(Color.web("#7aaceb", .5)); highlight.setStroke(null);
        caret.setManaged(false); caret.setMouseTransparent(true);
        caret.setFill(null); caret.setStroke(Color.BLACK);
        flow.setMouseTransparent(true);
        getChildren().addAll(highlight, flow, caret);
        widthProperty().addListener(observable -> refresh());
        heightProperty().addListener(observable -> refresh());
        focusedProperty().addListener(observable -> refreshSelection());
        tool.draftProperty().addListener(observable -> refresh());
        tool.caretProperty().addListener(observable -> refreshSelection());
        tool.anchorProperty().addListener(observable -> refreshSelection());
        setOnMousePressed(event -> {
            if (event.getButton() != MouseButton.PRIMARY) { return; }
            requestFocus();
            int index = hit(event.getX(), event.getY());
            if (event.getClickCount() >= 3) { selectAll(); }
            else if (event.getClickCount() == 2) {
                int start = index, end = index;
                while (start > 0 && !Character.isWhitespace(getText().charAt(start - 1))) { start--; }
                while (end < getText().length() && !Character.isWhitespace(getText().charAt(end))) { end++; }
                selectRange(start, end);
            } else { selectRange(event.isShiftDown() ? tool.getAnchor() : index, index); }
            event.consume();
        });
        setOnMouseDragged(event -> {
            selectRange(tool.getAnchor(), hit(event.getX(), event.getY())); event.consume();
        });
        setOnKeyTyped(event -> {
            String text = event.getCharacter();
            if (!event.isControlDown() && !event.isMetaDown() && !text.isEmpty()
                    && text.codePoints().noneMatch(Character::isISOControl)) {
                replaceSelection(text); event.consume();
            }
        });
        setOnKeyPressed(this::keyPressed);
        setOnScroll(event -> {
            scrollY = Math.max(0, Math.min(Math.max(0, flow.getHeight() - getHeight()), scrollY - event.getDeltaY()));
            flow.relocate(0, -scrollY); refreshSelection(); event.consume();
        });
    }

    public String getText() { return tool.getText(); }
    public String getSelectedText() { return tool.getSelectedText(); }
    public ReadOnlyStringProperty selectedTextProperty() { return tool.selectedTextProperty(); }
    public void selectAll() { selectRange(0, getText().length()); }
    public void selectRange(int anchor, int caret) { tool.selectRange(anchor, caret); refreshSelection(); }
    public void replaceSelection(String text) { tool.replaceSelection(text); refreshSelection(); }
    public void copy() {
        if (getSelectedText().isEmpty()) { return; }
        ClipboardContent content = new ClipboardContent(); content.putString(getSelectedText());
        Clipboard.getSystemClipboard().setContent(content);
    }
    public void cut() { if (!getSelectedText().isEmpty()) { copy(); replaceSelection(""); } }
    public void paste() {
        if (Clipboard.getSystemClipboard().hasString()) { replaceSelection(Clipboard.getSystemClipboard().getString()); }
    }

    /** Text index closest to x, y. */
    private int hit(double x, double y) {
        return Math.max(0, Math.min(getText().length(), flow.hitTest(new Point2D(x, y + scrollY)).getInsertionIndex()));
    }
    private int previous(int index) { return index == 0 ? 0 : getText().offsetByCodePoints(index, -1); }
    private int next(int index) { return index == getText().length() ? index : getText().offsetByCodePoints(index, 1); }
    private void move(int position, boolean extend) { selectRange(extend ? tool.getAnchor() : position, position); }
    /** Ctrl/Cmd shortcuts, arrow keys, backspace, delete and enter. */
    private void keyPressed(KeyEvent event) {
        int c = tool.getCaret(), a = tool.getAnchor();
        boolean shortcut = event.isShortcutDown();
        if (shortcut) {
            switch (event.getCode()) {
                case A -> selectAll();
                case C -> copy();
                case X -> cut();
                case V -> paste();
                case Z -> { if (event.isShiftDown()) { tool.redoEdit(); } else { tool.undoEdit(); } }
                case Y -> tool.redoEdit();
                default -> { if (event.getCode() != javafx.scene.input.KeyCode.HOME
                        && event.getCode() != javafx.scene.input.KeyCode.END) { return; } }
            }
            if (event.getCode() != javafx.scene.input.KeyCode.HOME && event.getCode() != javafx.scene.input.KeyCode.END) {
                event.consume(); return;
            }
        }
        switch (event.getCode()) {
            case LEFT -> move(!event.isShiftDown() && a != c ? Math.min(a, c) : previous(c), event.isShiftDown());
            case RIGHT -> move(!event.isShiftDown() && a != c ? Math.max(a, c) : next(c), event.isShiftDown());
            case UP, DOWN, HOME, END -> {
                Path location = new Path(flow.caretShape(c, true));
                var b = location.getBoundsInLocal();
                double x = b.getMinX(), y = b.getCenterY() - scrollY;
                switch (event.getCode()) {
                    case HOME -> x = 0;
                    case END -> x = Math.max(0, getWidth() - 1);
                    case UP -> y -= Math.max(1, b.getHeight());
                    case DOWN -> y += Math.max(1, b.getHeight());
                    default -> {}
                }
                int target = shortcut ? (event.getCode() == javafx.scene.input.KeyCode.HOME ? 0 : getText().length()) : hit(x, y);
                move(target, event.isShiftDown());
            }
            case BACK_SPACE -> { if (a == c) { selectRange(previous(c), c); } replaceSelection(""); }
            case DELETE -> { if (a == c) { selectRange(c, next(c)); } replaceSelection(""); }
            case ENTER -> { if (shortcut) { return; } replaceSelection("\n"); }
            default -> { return; }
        }
        event.consume();
    }

    private void refresh() {
        if (tool.getDraft() == null) { return; }
        tool.getDraft().getDocument().fill(flow);
        if (flow.getChildren().isEmpty()) {
            Text empty = new Text(" "); empty.setFont(tool.getFormat().getFont());
            flow.getChildren().add(empty);
        }
        flow.setTextAlignment(tool.getDraft().getFormat().getAlignment());
        double width = Math.max(1, getWidth());
        flow.resize(width, Math.max(1, flow.prefHeight(width)));
        flow.layout();
        clip.setWidth(width); clip.setHeight(Math.max(1, getHeight()));
        scrollY = Math.min(scrollY, Math.max(0, flow.getHeight() - getHeight()));
        refreshSelection();
    }

    private void refreshSelection() {
        if (tool.getDraft() == null) { return; }
        int length = getText().length();
        int c = Math.min(length, tool.getCaret()), a = Math.min(length, tool.getAnchor());
        caret.getElements().setAll(flow.caretShape(c, true));
        var bounds = caret.getBoundsInLocal();
        if (isFocused()) {
            if (bounds.getMaxY() > scrollY + getHeight()) { scrollY = bounds.getMaxY() - getHeight(); }
            if (bounds.getMinY() < scrollY) { scrollY = Math.max(0, bounds.getMinY()); }
        }
        flow.relocate(0, -scrollY); caret.setLayoutY(-scrollY); highlight.setLayoutY(-scrollY);
        highlight.getElements().setAll(flow.rangeShape(Math.min(a, c), Math.max(a, c)));
        highlight.setVisible(a != c);
        caret.setVisible(isFocused() && a == c);
    }
}
