package cs.utoronto.utm.assignment2.paint;
import javafx.scene.canvas.GraphicsContext;
import java.util.Objects;
/** Places the configured text at the selected canvas position. */
public class TextTool implements DrawingTool {
    private final PaintModel model;
    private String text = "Text";
    private double fontSize = 24;
    private TextShape preview;
    public TextTool(PaintModel model) { this.model = model; }
    public String getText() { return text; }
    public double getFontSize() { return fontSize; }
    public void setText(String text) { this.text = Objects.requireNonNull(text); }
    public void setFontSize(double fontSize) {
        if (!Double.isFinite(fontSize) || fontSize <= 0) {
            throw new IllegalArgumentException("Font size must be positive and finite");
        }
        this.fontSize = fontSize;
    }
    @Override
    public void mousePressed(Point point) {
        preview = text.isBlank() ? null
                : new TextShape(point, text, fontSize, model.getCurrentStyle());
    }
    @Override
    public void mouseDragged(Point point) {
        if (preview != null) { preview.setPosition(point); }
    }
    @Override
    public void mouseReleased(Point point) {
        if (preview == null) { return; }
        preview.setPosition(point);
        TextShape completed = preview;
        preview = null;
        model.addShape(completed);
    }
    @Override
    public void drawPreview(GraphicsContext graphics) {
        if (preview != null) { preview.draw(graphics); }
    }
    @Override
    public void cancel() { preview = null; }
}
