package cs.utoronto.utm.assignment2.paint;

import javafx.geometry.Insets;
import javafx.scene.control.ColorPicker;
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
                        new DrawingStyle(colorPicker.getValue())
                );
            }
        });

        getChildren().addAll(colorLabel, colorPicker);
    }
}