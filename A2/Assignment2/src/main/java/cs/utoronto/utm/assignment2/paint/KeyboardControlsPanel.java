package cs.utoronto.utm.assignment2.paint;

import javafx.geometry.Pos;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;

/** Compact keyboard mode control; instructions are available on focus/hover. */
public class KeyboardControlsPanel extends HBox {
    public KeyboardControlsPanel(KeyboardDrawingController controller) {
        super(10);
        setAlignment(Pos.CENTER_LEFT);
        CheckBox mode = new CheckBox("Keyboard drawing");
        mode.setId("keyboardDrawingMode");
        String help = "On the canvas: arrows move 1 pixel; Shift + arrows move 10. Enter/Space starts or finishes; Escape cancels. Tab moves between controls.";
        mode.setAccessibleHelp(help); mode.setTooltip(new Tooltip(help));
        mode.setOnAction(event -> controller.setEnabled(mode.isSelected()));
        getChildren().add(mode);
    }
}
