package cs.utoronto.utm.assignment2.paint;

import javafx.geometry.Insets;
import javafx.scene.control.ColorPicker;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;

/**
 * Controls the settings used for new drawings.
 */
public class DrawingSettingsPanel extends HBox {

    public DrawingSettingsPanel(PaintModel model) {
        super(10);
        setPadding(new Insets(8));

        ColorPicker colorPicker =
                new ColorPicker(model.getCurrentStyle().getColor());
        colorPicker.setId("colorPicker");
        colorPicker.setAccessibleText("Drawing colour");

        Label colorLabel = new Label("Colour:");
        colorLabel.setLabelFor(colorPicker);

        colorPicker.setOnAction(event -> {
            if (colorPicker.getValue() != null) {
                model.setCurrentStyle(
                        new DrawingStyle(
                                colorPicker.getValue(),
                                model.getCurrentStyle().isFilled(),
                                model.getCurrentStyle().getLineWidth()
                        )
                );
            }
        });

        ComboBox<String> fillStylePicker = new ComboBox<>();
        fillStylePicker.getItems().addAll("Filled", "Outline");
        fillStylePicker.setValue(
                model.getCurrentStyle().isFilled() ? "Filled" : "Outline"
        );
        fillStylePicker.setId("fillStylePicker");
        fillStylePicker.setAccessibleText("Fill style");

        Label fillLabel = new Label("Fill:");
        fillLabel.setLabelFor(fillStylePicker);

        fillStylePicker.setOnAction(event -> {
            if (fillStylePicker.getValue() != null) {
                model.setCurrentStyle(
                        new DrawingStyle(
                                model.getCurrentStyle().getColor(),
                                "Filled".equals(fillStylePicker.getValue()),
                                model.getCurrentStyle().getLineWidth()
                        )
                );
            }
        });

        ComboBox<Integer> lineWidthPicker = new ComboBox<>();
        for (int width = 1; width <= 10; width++) {
            lineWidthPicker.getItems().add(width);
        }
        lineWidthPicker.setValue((int) model.getCurrentStyle().getLineWidth());
        lineWidthPicker.setId("lineWidthPicker");
        lineWidthPicker.setAccessibleText("Line thickness");

        Label lineWidthLabel = new Label("Thickness:");
        lineWidthLabel.setLabelFor(lineWidthPicker);

        lineWidthPicker.setOnAction(event -> {
            if (lineWidthPicker.getValue() != null) {
                model.setCurrentStyle(
                        new DrawingStyle(
                                model.getCurrentStyle().getColor(),
                                model.getCurrentStyle().isFilled(),
                                lineWidthPicker.getValue().doubleValue()
                        )
                );
            }
        });

        getChildren().addAll(
                colorLabel, colorPicker, fillLabel, fillStylePicker,
                lineWidthLabel, lineWidthPicker
        );
    }
}
