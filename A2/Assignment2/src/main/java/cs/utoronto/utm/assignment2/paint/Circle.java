package cs.utoronto.utm.assignment2.paint;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

import java.util.ArrayList;
import java.util.List;

public class Circle implements Shape {
        private Point centre;
        private double radius;

        public Circle(Point centre, double radius){
                this.centre = centre;
                this.radius = radius;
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
            graphics.setFill(Color.GREEN);
            graphics.fillOval(
                    centre.x - radius,
                    centre.y - radius,
                    2 * radius,
                    2 * radius
            );
        }
}
