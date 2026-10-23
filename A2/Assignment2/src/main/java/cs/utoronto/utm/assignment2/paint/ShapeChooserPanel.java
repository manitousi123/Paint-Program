package cs.utoronto.utm.assignment2.paint;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.scene.control.Button;
import javafx.scene.layout.GridPane;
import javafx.scene.canvas.Canvas; //new javafx imports line 6-9
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

/** Displays drawing-tool icons and sends the chosen mode to the view. */

public class ShapeChooserPanel extends GridPane implements EventHandler<ActionEvent> {

        private View view;
        private static final double BUTTON_MIN_WIDTH = 100; //lines 15-18 new additions
        private static final double ICON_WIDTH = 48;
        private static final double ICON_HEIGHT = 32;
        private static final double ICON_LINE_WIDTH = 2;

        public ShapeChooserPanel(View view) {

                this.view = view;

                String[] buttonLabels = { "Circle", "Rectangle", "Square", "Squiggle", "Polyline" };

                int row = 0;
                for (String label : buttonLabels) {
//                        Button button = new Button(label); commented out what was there previously
//                        button.setMinWidth(100); lines 21 - 28 are new additions
                        Button button = new Button();
                        button.setGraphic(createIcon(label));
                        button.setMinWidth(BUTTON_MIN_WIDTH);

// Preserve the mode name independently of its visible icon.
                        button.setId(label);
                        button.setAccessibleText(label);
                        this.add(button, 0, row);
                        row++;
                        button.setOnAction(this);
                }
        }
        /** New method. Builds a separate icon node for one drawing mode. */
        private Canvas createIcon(String mode) {
                Canvas icon = new Canvas(ICON_WIDTH, ICON_HEIGHT);
                GraphicsContext graphics = icon.getGraphicsContext2D();

                graphics.setStroke(Color.BLACK);
                graphics.setLineWidth(ICON_LINE_WIDTH);

                // Coordinates describe each symbol inside the 48-by-32 icon.
                switch (mode) {
                        case "Circle":
                                graphics.strokeOval(12, 4, 24, 24);
                                break;

                        case "Rectangle":
                                graphics.strokeRect(5, 6, 38, 20);
                                break;

                        case "Square":
                                graphics.strokeRect(12, 4, 24, 24);
                                break;

                        case "Squiggle":
                                graphics.beginPath();
                                graphics.moveTo(4, 22);
                                graphics.bezierCurveTo(12, 2, 20, 2, 24, 16);
                                graphics.bezierCurveTo(28, 30, 36, 30, 44, 10);
                                graphics.stroke();
                                break;

                        case "Polyline":
                                graphics.strokePolyline(
                                        new double[] {4, 16, 29, 44},
                                        new double[] {25, 6, 25, 8},
                                        4
                                );
                                break;

                        default:
                                throw new IllegalArgumentException(
                                        "Unknown drawing mode: " + mode
                                );
                }

                return icon;
        }
        @Override
        public void handle(ActionEvent event) {
                String command = ((Button) event.getSource()).getId(); // change 1 .getText(); to .getId();
                view.setMode(command);
                System.out.println(command);
        }
}


