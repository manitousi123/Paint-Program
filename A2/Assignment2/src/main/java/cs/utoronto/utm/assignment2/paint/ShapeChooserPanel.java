package cs.utoronto.utm.assignment2.paint;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Tooltip;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;

/**
 * Selection, drawing tools and a compact scrollable shape gallery.
 * To add a shape add it to names/strategies below and give it an icon in ToolIcons.
 */
public class ShapeChooserPanel extends HBox implements EventHandler<ActionEvent> {
    private static final int GALLERY_COLUMNS = 3;
    private static final String DEFAULT_TOOL = "Circle";

    private final View view;
    private Button selectedButton;

    public ShapeChooserPanel(View view) {
        this.view = view;
        PaintModel model = view.getPaintModel();
        PaintPanel panel = view.getPaintPanel();
        setAlignment(Pos.CENTER_LEFT);
        setId("drawingRibbon");
        Button select = modeButton("Select", "Select and move shapes", new SelectTool(model));
        select.setText("Selection");
        select.setAccessibleText("Selection");
        select.setPrefSize(80, 66);
        VBox selection = category("Selection", select);

        GridPane tools = new GridPane();
        tools.setHgap(3); tools.setVgap(3);
        tools.add(namedTool("Fill", "Fill bucket", "Fill a connected area with the current colour", new FillTool(model, panel)), 0, 0);
        tools.add(namedTool("Dropper", "Color selector", "Pick a colour from the drawing", new DropperTool(model, panel)), 1, 0);
        tools.add(namedTool("Text", "Text", "Place and edit a text box", view.getTextTool()), 2, 0);
        tools.add(namedTool("Eraser", "Eraser", "White eraser; width setting changes its size", new EraserTool(model)), 0, 1);
        tools.add(namedTool("Zoom", "Zoom", "Click to zoom in; right-click to zoom out", new ZoomTool(panel)), 1, 1);

        Button freeDraw = shapeButton("Squiggle", "Draw a freehand stroke", new SquiggleTool(model));
        freeDraw.setAccessibleText("Free draw");
        freeDraw.setPrefSize(76, 66);

        GridPane shapes = new GridPane();
        shapes.setHgap(2); shapes.setVgap(2); shapes.setPadding(new Insets(3));
        String[] names = {"Line", "Arrow", "Circle", "Rectangle", "Square", "Triangle", "Oval"};
        DrawingTool[] strategies = {new LineTool(model), new ArrowTool(model), new CircleTool(model),
                new BoxShapeTool(model, Rectangle::new), new BoxShapeTool(model, Square::new),
                new BoxShapeTool(model, Triangle::new), new BoxShapeTool(model, Oval::new)};
        for (int i = 0; i < names.length; i++) {
            Button button = shapeButton(names[i], names[i], strategies[i]);
            shapes.add(button, i % GALLERY_COLUMNS, i / GALLERY_COLUMNS);
            if (names[i].equals(DEFAULT_TOOL)) { view.setTool(strategies[i]); selectButton(button); }
        }
        ScrollPane gallery = new ScrollPane(shapes);
        gallery.setId("shapeGallery");
        gallery.getStyleClass().add("shape-gallery");
        gallery.setPrefViewportWidth(115);
        gallery.setPrefViewportHeight(66);
        gallery.setMinSize(134, 72); gallery.setMaxSize(134, 72);
        gallery.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        gallery.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        gallery.setAccessibleText("Shapes; scroll for more drawing modes");
        getChildren().addAll(selection, category("Tools", tools), category("Free draw", freeDraw), category("Shapes", gallery));
    }

    private Button namedTool(String name, String label, String description, DrawingTool strategy) {
        Button button = modeButton(name, description, strategy);
        button.setText(label);
        button.setAccessibleText(label);
        button.setMinWidth(100);
        button.setPrefWidth(100);
        return button;
    }

    private Button shapeButton(String name, String description, DrawingTool strategy) {
        Button button = modeButton(name, description, strategy);
        button.setGraphic(ToolIcons.create(name));
        return button;
    }

    private Button modeButton(String name, String description, DrawingTool strategy) {
        Button button = new Button();
        button.setId(name);
        button.setAccessibleText(name);
        button.setTooltip(new Tooltip(description));
        button.setMinSize(34, 32); button.setPrefSize(34, 32);
        button.getStyleClass().add("tool-button");
        button.setUserData(strategy);
        button.setOnAction(this);
        return button;
    }

    private VBox category(String title, Node content) {
        VBox group = new VBox(4);
        group.getStyleClass().add("ribbon-group");
        group.setAlignment(Pos.TOP_CENTER);
        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);
        Label label = new Label(title);
        label.getStyleClass().add("ribbon-label");
        group.getChildren().addAll(content, spacer, label);
        return group;
    }

    private void selectButton(Button button) {
        if (selectedButton != null) { selectedButton.getStyleClass().remove("selected-tool"); }
        selectedButton = button;
        selectedButton.getStyleClass().add("selected-tool");
    }

    @Override
    public void handle(ActionEvent event) {
        Button button = (Button)event.getSource();
        view.setTool((DrawingTool)button.getUserData());
        selectButton(button);
    }
}
