package cs.utoronto.utm.assignment2.paint;

import javafx.geometry.BoundingBox;
import javafx.geometry.Bounds;
import javafx.scene.canvas.GraphicsContext;

public class Circle implements Shape {
        private Point centre;
        private double radius;
        private final DrawingStyle style;

        public Circle(Point centre, double radius, DrawingStyle style) {
                this.centre = centre;
                this.radius = radius;
                this.style = style;
        }

        public Point getCentre() {
                return centre;
        }

        public void setCentre(Point centre) {
                this.centre = centre;
        }

        public double getRadius() {
                return radius;
        }

        public void setRadius(double radius) {
                this.radius = radius;
        }

        @Override
        public Bounds getBounds() {
            return new BoundingBox(centre.x - radius, centre.y - radius, 2 * radius, 2 * radius);
        }

        @Override
        public boolean contains(Point point) {
            return Math.hypot(point.x - centre.x, point.y - centre.y) <= radius + HIT_TOLERANCE;
        }

        @Override
        public Shape copy(double dx, double dy) {
            return new Circle(new Point(centre.x + dx, centre.y + dy), radius, style);
        }

        @Override
        public void draw(GraphicsContext graphics) {
            graphics.setLineWidth(style.getLineWidth());
            double x = centre.x - radius;
            double y = centre.y - radius;
            double diameter = 2 * radius;

            if (style.isFilled()) {
                graphics.setFill(style.getColor());
                graphics.fillOval(x, y, diameter, diameter);
            } else {
                graphics.setStroke(style.getColor());
                graphics.strokeOval(x, y, diameter, diameter);
            }
        }
}
