package cs.utoronto.utm.assignment2.paint;

import javafx.geometry.BoundingBox;
import javafx.geometry.Bounds;
import javafx.geometry.VPos;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.text.Font;
import javafx.scene.text.Text;

/** Text saved in the same drawing order as the other shapes. */
public class TextShape implements Shape {

    private Point position;
    private final String text;
    private final Font font;
    private final DrawingStyle style;

    public TextShape(Point position, String text, double fontSize, DrawingStyle style) {
        this.position = position;
        this.text = text;
        this.font = Font.font(fontSize);
        this.style = style;
    }

    public void setPosition(Point position) {
        this.position = position;
    }

    @Override
    public Bounds getBounds() {
        Text measure = new Text(text);
        measure.setFont(font);
        Bounds size = measure.getLayoutBounds();
        return new BoundingBox(position.x, position.y, size.getWidth(), size.getHeight());
    }
    @Override
    public Shape copy(double dx, double dy) {
        return new TextShape(new Point(position.x + dx, position.y + dy), text, font.getSize(), style);
    }

    @Override
    public void draw(GraphicsContext graphics) {
        graphics.save();
        graphics.setFont(font);
        graphics.setTextBaseline(VPos.TOP);
        graphics.setLineWidth(style.getLineWidth());

        if (style.isFilled()) {
            graphics.setFill(style.getColor());
            graphics.fillText(text, position.x, position.y);
        } else {
            graphics.setStroke(style.getColor());
            graphics.strokeText(text, position.x, position.y);
        }

        graphics.restore();
    }
}
