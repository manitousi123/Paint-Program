package cs.utoronto.utm.assignment2.paint;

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
        public void draw(GraphicsContext graphics) {
                graphics.setFill(style.getColor());
            graphics.fillOval(
                    centre.x - radius,
                    centre.y - radius,
                    2 * radius,
                    2 * radius
            );
        }
}
