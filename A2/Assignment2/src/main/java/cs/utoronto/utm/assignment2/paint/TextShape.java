package cs.utoronto.utm.assignment2.paint;

import javafx.geometry.BoundingBox;
import javafx.geometry.Bounds;
import javafx.geometry.Rectangle2D;
import javafx.geometry.VPos;
import javafx.scene.Group;
import javafx.scene.SnapshotParameters;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.WritableImage;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;
import javafx.scene.transform.Scale;

/** A saved text box, including its content, dimensions and formatting. */
public class TextShape implements Shape {
    private Point position;
    private final String text;
    private final StyledText document;
    private final double width;
    private final double height;
    private final TextFormat format;
    private final DrawingStyle style;
    private WritableImage cachedText;
    private double cachedScale;

    /** Retains support for shapes created with the original constructor. */
    public TextShape(Point position, String text, double fontSize, DrawingStyle style) {
        this(position, text, 0, 0,
                new TextFormat(Font.font(fontSize), false, false, TextAlignment.LEFT, null), style);
    }

    public TextShape(Point position, String text, double width, double height,
                     TextFormat format, DrawingStyle style) {
        this(position, StyledText.of(text, format, style), width, height, format, style);
    }

    private TextShape(Point position, StyledText document, double width, double height,
                      TextFormat format, DrawingStyle style) {
        this.position = position;
        this.document = document;
        this.text = document.getText();
        this.width = width;
        this.height = height;
        this.format = format;
        this.style = style;
    }

    public StyledText getDocument() { return document; }
    public TextShape withDocument(StyledText value) {
        return new TextShape(position, value, width, height, format, style);
    }

    public String getText() { return text; }
    public TextFormat getFormat() { return format; }
    public DrawingStyle getStyle() { return style; }
    public void setPosition(Point position) { this.position = position; }

    public TextShape withText(String value) {
        return text.equals(value) ? this
                : new TextShape(position, StyledText.of(value, format, style), width, height, format, style);
    }

    public TextShape withBounds(double x, double y, double w, double h) {
        if (position.x == x && position.y == y && width == w && height == h) { return this; }
        return new TextShape(new Point(x, y), document, w, h, format, style);
    }

    public TextShape withFormat(TextFormat value, DrawingStyle drawingStyle) {
        if (format == value && style == drawingStyle) { return this; }
        return new TextShape(position, document, width, height, value, drawingStyle);
    }

    @Override
    public Bounds getBounds() {
        if (width > 0 && height > 0) {
            return new BoundingBox(position.x, position.y, width, height);
        }
        Text measure = new Text(text);
        measure.setFont(format.getFont());
        Bounds size = measure.getLayoutBounds();
        return new BoundingBox(position.x, position.y, size.getWidth(), size.getHeight());
    }

    @Override
    public Shape copy(double dx, double dy) {
        return new TextShape(new Point(position.x + dx, position.y + dy), document,
                width, height, format, style);
    }

    @Override
    public void draw(GraphicsContext graphics) {
        graphics.save();
        if (width <= 0 || height <= 0) {
            graphics.setFont(format.getFont());
            graphics.setTextBaseline(VPos.TOP);
            graphics.setLineWidth(style.getLineWidth());
            if (style.isFilled()) {
                graphics.setFill(style.getColor());
                graphics.fillText(text, position.x, position.y);
            } else {
                graphics.setStroke(style.getColor());
                graphics.strokeText(text, position.x, position.y);
            }
        } else {
            if (format.getBackground() != null) {
                graphics.setFill(format.getBackground());
                graphics.fillRect(position.x, position.y, width, height);
            }
            var transform = graphics.getTransform();
            double scale = Math.max(0.25, Math.max(Math.hypot(transform.getMxx(), transform.getMyx()),
                    Math.hypot(transform.getMxy(), transform.getMyy())));
            if (cachedText == null || cachedScale != scale) {
                cachedText = renderText(scale);
                cachedScale = scale;
            }
            graphics.drawImage(cachedText, position.x, position.y, width, height);
        }
        graphics.restore();
    }

    private WritableImage renderText(double scale) {
        var flow = document.createFlow(Math.max(1, width - 8), format.getAlignment());
        flow.setLayoutX(4);
        flow.setLayoutY(4);
        SnapshotParameters parameters = new SnapshotParameters();
        parameters.setFill(Color.TRANSPARENT);
        parameters.setTransform(new Scale(scale, scale));
        parameters.setViewport(new Rectangle2D(0, 0, width * scale, height * scale));
        return new Group(flow).snapshot(parameters, null);
    }
}
