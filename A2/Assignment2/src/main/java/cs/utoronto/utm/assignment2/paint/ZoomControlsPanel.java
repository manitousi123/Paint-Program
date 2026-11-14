package cs.utoronto.utm.assignment2.paint;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
/** Enlarges the view without changing saved drawing coordinates. */
public class ZoomControlsPanel extends HBox {
    public ZoomControlsPanel(PaintPanel panel) {
        super(10);
        setPadding(new Insets(0, 8, 8, 8));
        ComboBox<String> zoom = new ComboBox<>();
        zoom.getItems().addAll("25%", "50%", "75%", "100%", "125%", "150%", "200%", "300%", "400%");
        zoom.setValue("100%");
        zoom.setId("zoomPicker");
        zoom.setAccessibleText("Canvas zoom");
        Label label = new Label("Zoom:");
        label.setLabelFor(zoom);
        Button out = new Button("Zoom out");
        out.setId("zoomOut");
        Button in = new Button("Zoom in");
        in.setId("zoomIn");
        Button reset = new Button("Reset to 100%");
        reset.setId("zoomReset");
        out.setOnAction(event -> zoom.getSelectionModel().selectPrevious());
        in.setOnAction(event -> zoom.getSelectionModel().selectNext());
        reset.setOnAction(event -> zoom.setValue("100%"));
        zoom.setOnAction(event -> {
            String value = zoom.getValue();
            if (value == null) { return; }
            panel.setZoom(Integer.parseInt(value.substring(0, value.length() - 1)) / 100.0);
            int index = zoom.getSelectionModel().getSelectedIndex();
            out.setDisable(index == 0);
            in.setDisable(index == zoom.getItems().size() - 1);
        });
        getChildren().addAll(label, out, zoom, in, reset);
    }
}
