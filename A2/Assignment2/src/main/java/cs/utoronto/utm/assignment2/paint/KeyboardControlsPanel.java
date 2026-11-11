package cs.utoronto.utm.assignment2.paint;
import javafx.geometry.Insets;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
/** Instructions and an opt-in keyboard drawing mode. */
public class KeyboardControlsPanel extends VBox {
    public KeyboardControlsPanel(KeyboardDrawingController controller) {
        super(4);
        setPadding(new Insets(0, 8, 8, 8));
        CheckBox mode = new CheckBox("Keyboard drawing");
        mode.setId("keyboardDrawingMode");
        mode.setAccessibleHelp("Use Tab to reach the canvas. Arrow keys move; Enter starts and finishes drawing.");
        mode.setOnAction(event -> controller.setEnabled(mode.isSelected()));
        Label status = new Label();
        status.setId("keyboardStatus");
        status.textProperty().bind(controller.statusProperty());
        Label help = new Label("On the canvas: arrows move 1 pixel; Shift + arrows move 10. Enter/Space starts or finishes; Esc cancels. Tab moves between controls.");
        help.setWrapText(true);
        getChildren().addAll(new HBox(12, mode, status), help);
    }
}
