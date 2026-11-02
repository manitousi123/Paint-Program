package cs.utoronto.utm.assignment2.paint;

import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

import java.util.ArrayList;
import java.util.Observable;
import java.util.Observer;
import java.util.Objects;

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
                graphics.setStroke(Color.BLACK);

                // Draw completed squiggles.
                ArrayList<Point> points = model.getPoints();

                for (int i = 0; i < points.size() - 1; i++) {
                        Point first = points.get(i);
                        Point second = points.get(i + 1);

                        if (first != null && second != null) {
                                graphics.strokeLine(
                                        first.x, first.y,
                                        second.x, second.y
                                );
                        }
                }

                // Draw completed circles.
                graphics.setFill(Color.GREEN);

                for (Circle circle : model.getCircles()) {
                        Point centre = circle.getCentre();
                        double radius = circle.getRadius();

                        graphics.fillOval(
                                centre.x - radius,
                                centre.y - radius,
                                2 * radius,
                                2 * radius
                        );
                }

                // Draw completed rectangles.
                graphics.setFill(Color.PURPLE);

                for (Rectangle rectangle : model.getRectangles()) {
                        Point first = rectangle.getC1();
                        Point second = rectangle.getC2();

                        graphics.fillRect(
                                Math.min(first.x, second.x),
                                Math.min(first.y, second.y),
                                Math.abs(second.x - first.x),
                                Math.abs(second.y - first.y)
                        );
                }

                // Draw completed squares.
                graphics.setFill(Color.BLUE);

                for (Square square : model.getSquares()) {
                    graphics.fillRect(
                            square.getX(),
                            square.getY(),
                            square.getSide(),
                            square.getSide()
                    );
                }

                // Draw completed triangles.
                graphics.setFill(Color.ORANGE);

                for (Triangle triangle : model.getTriangles()) {
                    graphics.fillPolygon(triangle.getXPoints(), triangle.getYPoints(), 3);
                }

                // Draw cp,pleted ovals
                graphics.setFill(Color.MAGENTA);
                for (Oval oval : model.getOvals())
                {
                        Point c1 = oval.getC1();
                        Point c2 = oval.getC2();
                        graphics.fillOval(
                                Math.min(c1.x, c2.x),
                                Math.min(c1.y, c2.y),
                                Math.abs(c2.x - c1.x),
                                Math.abs(c2.y - c1.y)
                        );

                }

                // Let the selected tool render its temporary preview.
                graphics.save();
                tool.drawPreview(graphics);
                graphics.restore();
        }
}