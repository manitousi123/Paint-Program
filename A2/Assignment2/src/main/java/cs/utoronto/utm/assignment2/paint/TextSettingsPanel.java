package cs.utoronto.utm.assignment2.paint;
import javafx.geometry.Insets;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
/** Content and font size for the Text tool. */
public class TextSettingsPanel extends HBox {
    public TextSettingsPanel(TextTool tool) {
        super(10);
        setPadding(new Insets(0, 8, 8, 8));
        TextField text = new TextField(tool.getText());
        text.setId("drawingText");
        text.setAccessibleText("Text to draw");
        text.setPrefColumnCount(24);
        text.textProperty().addListener((observable, oldValue, newValue) -> tool.setText(newValue));
        Label textLabel = new Label("Text:");
        textLabel.setLabelFor(text);
        ComboBox<Integer> size = new ComboBox<>();
        size.getItems().addAll(12, 16, 24, 32, 48, 72);
        size.setValue((int) tool.getFontSize());
        size.setId("fontSizePicker");
        size.setAccessibleText("Text size");
        size.setOnAction(event -> {
            if (size.getValue() != null) { tool.setFontSize(size.getValue()); }
        });
        Label sizeLabel = new Label("Font size:");
        sizeLabel.setLabelFor(size);
        getChildren().addAll(textLabel, text, sizeLabel, size);
    }
}
