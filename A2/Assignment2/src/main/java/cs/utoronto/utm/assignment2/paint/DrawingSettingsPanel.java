package cs.utoronto.utm.assignment2.paint;

import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import java.util.ArrayList;
import java.util.List;

/** Shape style controls and the shared top colour palette. */
public class DrawingSettingsPanel extends HBox {
    private static final int PALETTE_COLUMNS = 12;
    private final PaintModel model;
    private final TextTool textTool;
    private final ColorPicker colour = new ColorPicker();
    private final ComboBox<String> fill = new ComboBox<>();
    private final ComboBox<Integer> width = new ComboBox<>();
    private final Region current = new Region();
    private final List<Button> swatches = new ArrayList<>();
    /** Stops the listeners from firing while refresh() updates the controls. */
    private boolean updating;

    public DrawingSettingsPanel(PaintModel model, TextTool textTool) {
        this.model = model;
        this.textTool = textTool;
        setAlignment(Pos.CENTER_LEFT);
        fill.getItems().addAll("Filled", "Outline");
        fill.setId("fillStylePicker"); fill.setAccessibleText("Shape fill style");
        fill.setPrefWidth(96);
        for (int w = 1; w <= DrawingStyle.MAX_LINE_WIDTH; w++) { width.getItems().add(w); }
        width.setId("lineWidthPicker"); width.setAccessibleText("Line thickness and eraser size");
        width.setPrefWidth(70);
        GridPane style = new GridPane(); style.setHgap(6); style.setVgap(5);
        style.addRow(0, new Label("Fill"), fill);
        style.addRow(1, new Label("Width"), width);
        VBox styleGroup = group("Style", style);

        GridPane palette = new GridPane(); palette.setHgap(3); palette.setVgap(4);
        String[] values = {"#000000", "#777777", "#800000", "#ed1c24", "#ff7f27", "#fff200",
                "#b5e61d", "#22b14c", "#00a2e8", "#3f48cc", "#7030a0", "#a349a4",
                "#ffffff", "#c3c3c3", "#b97a57", "#ffaec9", "#ffc90e", "#efe4b0",
                "#d9f292", "#99d9ba", "#b5e1ed", "#99b9e8", "#c8bfe7", "#e8bee8"};
        String[] names = {"Black", "Grey", "Maroon", "Red", "Orange", "Yellow", "Lime", "Green",
                "Cyan", "Blue", "Purple", "Violet", "White", "Light grey", "Brown", "Pink", "Gold",
                "Cream", "Light lime", "Mint", "Pale blue", "Light blue", "Lavender", "Pale violet"};
        for (int i = 0; i < values.length; i++) {
            Color value = Color.web(values[i]);
            Button swatch = new Button();
            swatch.setMinSize(18, 18); swatch.setPrefSize(18, 18); swatch.setMaxSize(18, 18);
            swatch.getStyleClass().add("colour-swatch");
            swatch.setStyle("-fx-background-color: " + values[i] + ";");
            swatch.setAccessibleText(names[i]); swatch.setTooltip(new Tooltip(names[i]));
            swatch.setUserData(value);
            swatch.setOnAction(event -> chooseColour(value));
            swatches.add(swatch); palette.add(swatch, i % PALETTE_COLUMNS, i / PALETTE_COLUMNS);
        }
        current.setMinSize(32, 32); current.setPrefSize(32, 32); current.setMaxSize(32, 32);
        current.setAccessibleText("Current drawing colour");
        current.setId("selectedColour");
        colour.setId("colorPicker");
        colour.setAccessibleText("More colours and custom colour");
        colour.setTooltip(new Tooltip("More preset colours and Custom Color"));
        colour.setOnAction(event -> {
            if (!updating && colour.getValue() != null) { chooseColour(colour.getValue()); }
        });
        HBox colours = new HBox(10, current, palette, colour); colours.setAlignment(Pos.CENTER);
        getChildren().addAll(styleGroup, group("Colours", colours));

        fill.setOnAction(event -> {
            if (!updating && fill.getValue() != null) {
                DrawingStyle old = model.getCurrentStyle();
                model.setCurrentStyle(new DrawingStyle(old.getColor(), "Filled".equals(fill.getValue()), old.getLineWidth()));
            }
        });
        width.setOnAction(event -> {
            if (!updating && width.getValue() != null) {
                DrawingStyle old = model.getCurrentStyle();
                model.setCurrentStyle(new DrawingStyle(old.getColor(), old.isFilled(), width.getValue()));
            }
        });
        model.currentStyleProperty().addListener(observable -> refresh());
        refresh();
    }

    private VBox group(String title, javafx.scene.Node content) {
        VBox box = new VBox(4); box.setAlignment(Pos.CENTER);
        box.getStyleClass().add("ribbon-group");
        Region spacer = new Region(); VBox.setVgrow(spacer, Priority.ALWAYS);
        Label caption = new Label(title); caption.getStyleClass().add("ribbon-label");
        box.getChildren().addAll(content, spacer, caption);
        return box;
    }

    private void chooseColour(Color value) {
        model.setCurrentStyle(model.getCurrentStyle().withColor(value));
        if (textTool != null && textTool.selectedProperty().get()) { textTool.setColour(value); }
    }

    private void refresh() {
        updating = true;
        DrawingStyle value = model.getCurrentStyle();
        fill.setValue(value.isFilled() ? "Filled" : "Outline");
        width.setValue((int)value.getLineWidth());
        Color c = value.getColor();
        colour.setValue(c);
        current.setStyle("-fx-background-radius: 0; -fx-border-radius: 0; -fx-border-color: #929292;"
                + "-fx-border-width: 2; -fx-background-color: rgba(" + (int)(c.getRed()*255) + ","
                + (int)(c.getGreen()*255) + "," + (int)(c.getBlue()*255) + "," + c.getOpacity() + ");");
        for (Button swatch : swatches) {
            swatch.getStyleClass().remove("selected-swatch");
            if (swatch.getUserData().equals(c)) { swatch.getStyleClass().add("selected-swatch"); }
        }
        updating = false;
    }
}
