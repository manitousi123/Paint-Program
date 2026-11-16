package cs.utoronto.utm.assignment2.paint;

import javafx.scene.canvas.Canvas;
import javafx.scene.Parent;
import javafx.scene.Node;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

/** Icons for the shape gallery and free draw. */
public final class ToolIcons {
    private ToolIcons() {}

    public static Canvas create(String name) {
        Canvas icon = new Canvas(28, 28);
        icon.getStyleClass().add("tool-icon");
        icon.setUserData(name);
        paint(icon, name, false);
        return icon;
    }

    public static void refreshTheme(Parent root, boolean dark) {
        for (Node node : root.lookupAll(".tool-icon")) {
            if (node instanceof Canvas icon) { paint(icon, (String)icon.getUserData(), dark); }
        }
    }

    private static void paint(Canvas icon, String name, boolean dark) {
        GraphicsContext g = icon.getGraphicsContext2D();
        g.setTransform(1, 0, 0, 1, 0, 0);
        g.clearRect(0, 0, icon.getWidth(), icon.getHeight());
        g.save();
        g.setLineDashes();
        g.setStroke(Color.web(dark ? "#eeeeee" : "#303030"));
        g.setFill(Color.web(dark ? "#eeeeee" : "#303030"));
        g.setLineWidth(1.6);
        switch (name) {
            case "Circle" -> g.strokeOval(5, 5, 18, 18);
            case "Rectangle" -> g.strokeRect(3, 7, 22, 14);
            case "Square" -> g.strokeRect(5, 5, 18, 18);
            case "Oval" -> g.strokeOval(3, 7, 22, 14);
            case "Triangle" -> g.strokePolygon(new double[]{14, 25, 3}, new double[]{4, 24, 24}, 3);
            case "Line" -> g.strokeLine(4, 23, 24, 5);
            case "Arrow" -> {
                g.strokeLine(3, 22, 24, 6);
                g.strokePolyline(new double[]{13, 24, 20}, new double[]{6, 6, 17}, 3);
            }
            case "Squiggle" -> {
                g.beginPath(); g.moveTo(2, 21);
                g.bezierCurveTo(8, 1, 13, 2, 15, 15);
                g.bezierCurveTo(19, 29, 24, 23, 26, 6); g.stroke();
            }
            default -> throw new IllegalArgumentException("Unknown icon: " + name);
        }
        g.restore();
    }
}
