package cs.utoronto.utm.assignment2.paint;

import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;

import java.util.Objects;
import java.util.Observable;
import java.util.Observer;

/**
 * Drawing surface.
 * Delegates mouse input to the selected DrawingTool strategy.
 */
public class PaintPanel extends Canvas implements Observer {
        private final PaintModel model;
        private DrawingTool tool;

        public PaintPanel(PaintModel model) {
                super(300, 300);

                this.model = model;
                this.tool = new CircleTool(model);
                model.addObserver(this);

                setOnMousePressed(event -> {
                        tool.mousePressed(
                                new Point(event.getX(), event.getY())
                        );
                        redraw();
                });

                setOnMouseDragged(event -> {
                        tool.mouseDragged(
                                new Point(event.getX(), event.getY())
                        );
                        redraw();
                });

                setOnMouseReleased(event -> {
                        tool.mouseReleased(
                                new Point(event.getX(), event.getY())
                        );
                        redraw();
                });
        }

        public void setTool(DrawingTool nextTool) {
                Objects.requireNonNull(nextTool, "Drawing tool cannot be null");

                tool.cancel();
                tool = nextTool;
                redraw();
        }

        @Override
        public void update(Observable observable, Object argument) {
                redraw();
        }

        private void redraw() {
            GraphicsContext graphics = getGraphicsContext2D();

            graphics.clearRect(0, 0, getWidth(), getHeight());

            // Draw completed shapes in the order they were created.
            for (Shape shape : model.getShapes()) {
                shape.draw(graphics);
            }

            // Let the selected tool render its temporary preview.
            graphics.save();
            tool.drawPreview(graphics);
            graphics.restore();
        }
}