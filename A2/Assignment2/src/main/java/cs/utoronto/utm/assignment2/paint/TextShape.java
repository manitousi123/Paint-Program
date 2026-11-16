package cs.utoronto.utm.assignment2.paint;

import javafx.geometry.BoundingBox;
import javafx.geometry.Bounds;
import javafx.geometry.Rectangle2D;
import javafx.scene.Group;
import javafx.scene.SnapshotParameters;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.WritableImage;
import javafx.scene.paint.Color;
import javafx.scene.transform.Scale;

/**
 * A saved text box, including its content, dimensions and formatting.
 * The text is drawn as an image that only gets redone when the zoom changes.
 */
public class TextShape implements Shape {
    /** Space between the box edge and the text. */
    public static final double PADDING = 4;
    /** Don't render text smaller than this so it stays readable zoomed out. */
    private static final double MIN_RENDER_SCALE = 0.25;

    private final Point position;
    private final String text;
    private final StyledText document;
    private final double width;
    private final double height;
    private final TextFormat format;
    private final DrawingStyle style;
    private WritableImage cachedText;
    private double cachedScale;

    public TextShape(Point position, String text, double width, double height,
                     TextFormat format, DrawingStyle style) {
        this(position, StyledText.of(text, format, style), width, height, format, style);
    }

    private TextShape(Point position, StyledText document, double width, double height,
                      TextFormat format, DrawingStyle style) {
        if (!(width > 0 && height > 0)) {
            throw new IllegalArgumentException("A text box needs a positive width and height");
        }
        this.position = position;
        this.document = document;
        this.text = document.getText();
        this.width = width;
        this.height = height;
        this.format = format;
        this.style = new DrawingStyle(style.getColor());
    }

    public StyledText getDocument() { return document; }
    public TextShape withDocument(StyledText value) {
        return new TextShape(position, value, width, height, format, style);
    }

    public String getText() { return text; }
    public TextFormat getFormat() { return format; }
    public DrawingStyle getStyle() { return style; }
    public TextShape withBounds(double x, double y, double w, double h) {
        if (position.x == x && position.y == y && width == w && height == h) { return this; }
        return new TextShape(new Point(x, y), document, w, h, format, style);
    }

    public TextShape withFormat(TextFormat value, DrawingStyle drawingStyle) {
        if (format == value && style == drawingStyle) { return this; }
        return new TextShape(position, document, width, height, value, drawingStyle);
    }

    @Override
    public boolean autoSelectAfterCreation() { return false; }

    @Override
    public Bounds getBounds() {
        return new BoundingBox(position.x, position.y, width, height);
    }

    @Override
    public Shape copy(double dx, double dy) {
        return new TextShape(new Point(position.x + dx, position.y + dy), document,
                width, height, format, style);
    }

    @Override
    public void draw(GraphicsContext graphics) {
        graphics.save();
        if (format.getBackground() != null) {
            graphics.setFill(format.getBackground());
            graphics.fillRect(position.x, position.y, width, height);
        }
        // render at the current zoom so the text isn't blurry
        var transform = graphics.getTransform();
        double scale = Math.max(MIN_RENDER_SCALE, Math.max(Math.hypot(transform.getMxx(), transform.getMyx()),
                Math.hypot(transform.getMxy(), transform.getMyy())));
        if (cachedText == null || cachedScale != scale) {
            cachedText = renderText(scale);
            cachedScale = scale;
        }
        graphics.drawImage(cachedText, position.x, position.y, width, height);
        graphics.restore();
    }

    private WritableImage renderText(double scale) {
        var flow = document.createFlow(Math.max(1, width - 2 * PADDING), format.getAlignment());
        flow.setLayoutX(PADDING);
        flow.setLayoutY(PADDING);
        SnapshotParameters parameters = new SnapshotParameters();
        parameters.setFill(Color.TRANSPARENT);
        parameters.setTransform(new Scale(scale, scale));
        parameters.setViewport(new Rectangle2D(0, 0, width * scale, height * scale));
        return new Group(flow).snapshot(parameters, null);
    }
}
