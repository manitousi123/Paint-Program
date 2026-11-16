package cs.utoronto.utm.assignment2.paint;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Slider;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;

/** Percentage, minus/plus and slider controls for the bottom-right status bar. */
public class ZoomControlsPanel extends HBox {
    private final ComboBox<String> zoom = new ComboBox<>();
    private final Slider slider = new Slider(25, 400, 100);
    private final Button out = new Button("−");
    private final Button in = new Button("+");
    private final PaintPanel panel;
    private boolean updating;

    public ZoomControlsPanel(PaintPanel panel) {
        super(7);
        this.panel = panel;
        setAlignment(Pos.CENTER_RIGHT);
        setId("zoomControls");
        zoom.getItems().addAll("25%", "50%", "75%", "100%", "125%", "150%", "200%", "300%", "400%");
        zoom.setId("zoomPicker"); zoom.setAccessibleText("Canvas zoom"); zoom.setPrefWidth(84);
        out.setId("zoomOut"); out.setAccessibleText("Zoom out"); out.setTooltip(new Tooltip("Zoom out"));
        in.setId("zoomIn"); in.setAccessibleText("Zoom in"); in.setTooltip(new Tooltip("Zoom in"));
        slider.setId("zoomSlider"); slider.setAccessibleText("Canvas zoom percentage");
        slider.setMinWidth(100); slider.setPrefWidth(170); slider.setMaxWidth(220);
        slider.setBlockIncrement(10);
        slider.setTooltip(new Tooltip("Zoom from 25% to 400%"));
        out.setOnAction(event -> panel.changeZoom(false));
        in.setOnAction(event -> panel.changeZoom(true));
        zoom.setOnAction(event -> {
            if (!updating && zoom.getValue() != null) {
                String value = zoom.getValue();
                panel.setZoom(Double.parseDouble(value.substring(0, value.length() - 1)) / 100);
            }
        });
        slider.valueProperty().addListener(observable -> {
            if (!updating) { panel.setZoom(Math.round(slider.getValue()) / 100.0); }
        });
        panel.zoomProperty().addListener(observable -> refresh());
        getChildren().addAll(zoom, out, slider, in);
        refresh();
    }

    private void refresh() {
        updating = true;
        zoom.setValue(Math.round(panel.getZoom() * 100) + "%");
        slider.setValue(panel.getZoom() * 100);
        out.setDisable(panel.getZoom() <= 0.25);
        in.setDisable(panel.getZoom() >= 4);
        updating = false;
    }
}
