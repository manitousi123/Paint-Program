package cs.utoronto.utm.assignment2.paint;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.GridPane;
import javafx.scene.paint.Color;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Displays tool icons and associates each button with a drawing strategy.
 */
public class ShapeChooserPanel extends GridPane
        implements EventHandler<ActionEvent> {

        private final View view;

        private static final double BUTTON_MIN_WIDTH = 100;
        private static final double ICON_WIDTH = 48;
        private static final double ICON_HEIGHT = 32;
        private static final double ICON_LINE_WIDTH = 2;

        private static final String NORMAL_STYLE =
                "-fx-border-color: transparent; -fx-border-width: 2;";

        private static final String SELECTED_STYLE =
                "-fx-border-color: black; -fx-border-width: 2;";

        private Button selectedButton;

        public ShapeChooserPanel(View view) {
                this.view = view;

                PaintModel model = view.getPaintModel();

                Map<String, DrawingTool> tools = new LinkedHashMap<>();
                tools.put("Select", new SelectTool(model));
                tools.put("Circle", new CircleTool(model));
                tools.put("Rectangle", new RectangleTool(model));
                tools.put("Square", new SquareTool(model));
                tools.put("Triangle",  new TriangleTool(model));
                tools.put("Squiggle", new SquiggleTool(model));
                tools.put("Line", new LineTool(model));
                tools.put("Arrow", new ArrowTool(model));
                tools.put("Text", view.getTextTool());
                tools.put("Oval", new OvalTool(model));

                int row = 0;

                for (Map.Entry<String, DrawingTool> entry : tools.entrySet()) {
                        String label = entry.getKey();

                        Button button = new Button();
                        button.setGraphic(createIcon(label));
                        button.setMinWidth(BUTTON_MIN_WIDTH);
                        button.setId(label);
                        button.setAccessibleText(label);
                        button.setTooltip(new Tooltip(label));

                        // Associate the button with its drawing strategy.
                        button.setUserData(entry.getValue());

                        button.setStyle(NORMAL_STYLE);
                        button.setOnAction(this);
                        this.add(button, 0, row++);

                        if (label.equals("Circle")) {
                                view.setTool(entry.getValue());
                                selectButton(button);
                        }
                }
        }

        /**
         * Builds the visual icon for a tool button.
         */
        private Canvas createIcon(String mode) {
                Canvas icon = new Canvas(ICON_WIDTH, ICON_HEIGHT);
                GraphicsContext graphics = icon.getGraphicsContext2D();

                graphics.setStroke(Color.BLACK);
                graphics.setLineWidth(ICON_LINE_WIDTH);

                switch (mode) {
                        case "Select":
                                // Dashed box, like the selection outline on the canvas.
                                graphics.setLineDashes(4, 3);
                                graphics.strokeRect(8, 5, 32, 22);
                                break;
                        case "Circle":
                                graphics.strokeOval(12, 4, 24, 24);
                                break;

                        case "Rectangle":
                                graphics.strokeRect(5, 6, 38, 20);
                                break;

                        case "Square":
                                graphics.strokeRect(12, 4, 24, 24);
                                break;

                        case "Triangle":
                                graphics.strokePolygon(
                                        new double[]{24, 36, 12},
                                        new double[]{4, 28, 28},
                                        3
                                );
                                break;

                        case "Squiggle":
                                graphics.beginPath();
                                graphics.moveTo(4, 22);
                                graphics.bezierCurveTo(12, 2, 20, 2, 24, 16);
                                graphics.bezierCurveTo(28, 30, 36, 30, 44, 10);
                                graphics.stroke();
                                break;

                        case "Oval":
                                // same height and w and pos from rect
                                graphics.strokeOval(5,6,38,20);
                                break;

                        case "Text":
                                graphics.setFill(Color.BLACK);
                                graphics.fillText("T", 20, 23);
                                break;
                        case "Arrow":
                                graphics.strokeLine(5, 26, 43, 6);
                                graphics.strokePolyline(
                                        new double[]{30, 43, 37},
                                        new double[]{6, 6, 18}, 3);
                                break;
                        case "Line":
                                graphics.strokeLine(5, 26, 43, 6);
                                break;

                        default:
                                throw new IllegalArgumentException(
                                        "Unknown drawing mode: " + mode
                                );
                }

                return icon;
        }

        /**
         * Highlights the current button and clears the previous highlight.
         */
        private void selectButton(Button button) {
                if (selectedButton != null) {
                        selectedButton.setStyle(NORMAL_STYLE);
                }

                selectedButton = button;
                selectedButton.setStyle(SELECTED_STYLE);
        }

        @Override
        public void handle(ActionEvent event) {
                Button button = (Button) event.getSource();

                view.setTool((DrawingTool) button.getUserData());
                selectButton(button);
        }
}