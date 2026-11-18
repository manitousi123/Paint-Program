package cs.utoronto.utm.assignment2.paint;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Slider;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;

/** Percentage, minus/plus and slider controls for the bottom-right status bar. */
public class ZoomControlsPanel extends HBox {
    private static final double PERCENT = 100;
    private final ComboBox<String> zoom = new ComboBox<>();
    private final Slider slider = new Slider(PaintPanel.MIN_ZOOM * PERCENT, PaintPanel.MAX_ZOOM * PERCENT, PERCENT);
    private final Button out = new Button("−");
    private final Button in = new Button("+");
    private final PaintPanel panel;
    /** Stops the listeners from firing while refresh() updates the controls. */
    private boolean updating;

    public ZoomControlsPanel(PaintPanel panel) {
        super(7);
        this.panel = panel;
        setAlignment(Pos.CENTER_RIGHT);
        setId("zoomControls");
        for (double level : PaintPanel.getZoomLevels()) { zoom.getItems().add(percent(level)); }
        zoom.setId("zoomPicker"); zoom.setAccessibleText("Canvas zoom"); zoom.setPrefWidth(84);
        out.setId("zoomOut"); out.setAccessibleText("Zoom out"); out.setTooltip(new Tooltip("Zoom out"));
        in.setId("zoomIn"); in.setAccessibleText("Zoom in"); in.setTooltip(new Tooltip("Zoom in"));
        slider.setId("zoomSlider"); slider.setAccessibleText("Canvas zoom percentage");
        slider.setMinWidth(100); slider.setPrefWidth(170); slider.setMaxWidth(220);
        slider.setBlockIncrement(10);
        slider.setTooltip(new Tooltip("Zoom from " + percent(PaintPanel.MIN_ZOOM) + " to " + percent(PaintPanel.MAX_ZOOM)));
        out.setOnAction(event -> panel.changeZoom(false));
        in.setOnAction(event -> panel.changeZoom(true));
        zoom.setOnAction(event -> {
            if (!updating && zoom.getValue() != null) {
                String value = zoom.getValue();
                panel.setZoom(Double.parseDouble(value.substring(0, value.length() - 1)) / PERCENT);
            }
        });
        slider.valueProperty().addListener(observable -> {
            if (!updating) { panel.setZoom(Math.round(slider.getValue()) / PERCENT); }
        });
        panel.zoomProperty().addListener(observable -> refresh());
        getChildren().addAll(zoom, out, slider, in);
        refresh();
    }

    private static String percent(double zoom) {
        return Math.round(zoom * PERCENT) + "%";
    }

    private void refresh() {
        updating = true;
        zoom.setValue(percent(panel.getZoom()));
        slider.setValue(panel.getZoom() * PERCENT);
        out.setDisable(panel.getZoom() <= PaintPanel.MIN_ZOOM);
        in.setDisable(panel.getZoom() >= PaintPanel.MAX_ZOOM);
        updating = false;
    }
}
