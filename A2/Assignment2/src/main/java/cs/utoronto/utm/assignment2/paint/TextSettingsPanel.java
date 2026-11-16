package cs.utoronto.utm.assignment2.paint;

import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.FlowPane;
import javafx.scene.text.Font;
import javafx.scene.text.FontPosture;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;
import javafx.scene.paint.Color;

/** Formatting bar for the selected Text tool. Character settings affect selected text or subsequent typing. */
public class TextSettingsPanel extends FlowPane {
    /** Allowed font sizes. */
    private static final double MIN_FONT_SIZE = 6, MAX_FONT_SIZE = 144;

    private final ComboBox<String> family = new ComboBox<>();
    private final ComboBox<String> size = new ComboBox<>();
    private final ToggleButton bold = new ToggleButton("B");
    private final ToggleButton italic = new ToggleButton("I");
    private final ToggleButton underline = new ToggleButton("U");
    private final ToggleButton strike = new ToggleButton("S");
    private final ComboBox<String> alignment = new ComboBox<>();
    private final CheckBox background = new CheckBox("Background fill");
    private final ColorPicker backgroundColour = new ColorPicker(Color.WHITE);
    private final ColorPicker colour = new ColorPicker();
    private final TextTool tool;
    private final TextBoxEditor editor;
    /** Stops the listeners from firing while reload() updates the controls. */
    private boolean updating;

    public TextSettingsPanel(TextTool tool, TextBoxEditor editor) {
        super(8, 6);
        this.tool = tool;
        this.editor = editor;
        setPadding(new Insets(8));
        setId("textFormattingBar");
        visibleProperty().bind(tool.selectedProperty());
        managedProperty().bind(visibleProperty());
        family.getItems().setAll(Font.getFamilies());
        family.setPrefWidth(160);
        family.setId("textFontFamily");
        family.setAccessibleText("Text font family");
        size.getItems().addAll("8", "10", "11", "12", "14", "16", "18", "24", "32", "48", "72", "96");
        size.setEditable(true);
        size.setPrefWidth(75);
        size.setId("fontSizePicker");
        size.setAccessibleText("Text font size");
        ToggleButton[] buttons = {bold, italic, underline, strike};
        String[] ids = {"textBold", "textItalic", "textUnderline", "textStrikethrough"};
        String[] names = {"Bold", "Italic", "Underline", "Strikethrough"};
        for (int i = 0; i < buttons.length; i++) {
            buttons[i].setId(ids[i]);
            buttons[i].setAccessibleText(names[i]);
            buttons[i].setTooltip(new Tooltip(names[i]));
            buttons[i].setOnAction(event -> applyFormat());
        }
        bold.setStyle("-fx-font-weight: bold;");
        italic.setStyle("-fx-font-style: italic;");
        alignment.getItems().addAll("Left", "Centre", "Right");
        alignment.setId("textAlignment");
        alignment.setAccessibleText("Text alignment");
        background.setId("textBackgroundFill");
        backgroundColour.setId("textBackgroundColour");
        backgroundColour.setAccessibleText("Text background colour");
        backgroundColour.disableProperty().bind(background.selectedProperty().not());
        colour.setId("textColour");
        colour.setAccessibleText("Text colour");
        Button done = new Button("Done");
        done.setId("textDone");
        done.setOnAction(event -> tool.commit());
        done.disableProperty().bind(tool.draftProperty().isNull());
        Button cancel = new Button("Cancel");
        cancel.setId("textCancel");
        cancel.setOnAction(event -> tool.cancel());
        cancel.disableProperty().bind(tool.draftProperty().isNull());
        getChildren().addAll(new Label("Font:"), family, new Label("Size:"), size,
                bold, italic, underline, strike, alignment, new Label("Colour:"), colour,
                background, backgroundColour, done, cancel,
                new Label("Select text to format it, or change settings for new typing. Ctrl+Enter: done. Esc: cancel."));
        reload();
        family.setOnAction(event -> applyFormat());
        size.setOnAction(event -> applyFormat());
        alignment.setOnAction(event -> applyFormat());
        background.setOnAction(event -> applyFormat());
        backgroundColour.setOnAction(event -> applyFormat());
        colour.setOnAction(event -> {
            if (!updating && colour.getValue() != null) {
                tool.setColour(colour.getValue()); editor.requestEditorFocus();
            }
        });
        tool.formatProperty().addListener(observable -> reload());
        tool.draftProperty().addListener(observable -> reload());
        tool.selectedProperty().addListener(observable -> reload());
        tool.caretProperty().addListener(observable -> reload());
        tool.anchorProperty().addListener(observable -> reload());
    }

    private void reload() {
        updating = true;
        TextFormat value = tool.getFormat();
        Font font = value.getFont();
        family.setValue(font.getFamily());
        size.setValue(Double.toString(font.getSize()));
        String style = font.getStyle().toLowerCase(java.util.Locale.ROOT);
        bold.setSelected(style.contains("bold"));
        italic.setSelected(style.contains("italic") || style.contains("oblique"));
        underline.setSelected(value.isUnderline());
        strike.setSelected(value.isStrikethrough());
        alignment.setValue(switch (value.getAlignment()) {
            case CENTER -> "Centre"; case RIGHT -> "Right"; default -> "Left";
        });
        background.setSelected(value.getBackground() != null);
        if (value.getBackground() != null) { backgroundColour.setValue(value.getBackground()); }
        colour.setValue(tool.getDrawingStyle().getColor());
        updating = false;
    }

    /** Sends the settings to the text tool. Bad font sizes are ignored. */
    private void applyFormat() {
        if (updating || family.getValue() == null) { return; }
        double fontSize;
        try {
            fontSize = Double.parseDouble(size.getEditor().getText());
            if (!Double.isFinite(fontSize) || fontSize < MIN_FONT_SIZE || fontSize > MAX_FONT_SIZE) { reload(); return; }
        } catch (NumberFormatException exception) { reload(); return; }
        TextAlignment align = "Centre".equals(alignment.getValue()) ? TextAlignment.CENTER
                : "Right".equals(alignment.getValue()) ? TextAlignment.RIGHT : TextAlignment.LEFT;
        tool.setFormat(new TextFormat(Font.font(family.getValue(),
                bold.isSelected() ? FontWeight.BOLD : FontWeight.NORMAL,
                italic.isSelected() ? FontPosture.ITALIC : FontPosture.REGULAR, fontSize),
                underline.isSelected(), strike.isSelected(), align,
                background.isSelected() ? backgroundColour.getValue() : null));
        editor.requestEditorFocus();
    }
}
