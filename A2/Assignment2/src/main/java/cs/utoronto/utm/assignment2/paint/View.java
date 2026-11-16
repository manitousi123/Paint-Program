package cs.utoronto.utm.assignment2.paint;

import javafx.application.Platform;
import javafx.beans.binding.Bindings;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.scene.Scene;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuBar;
import javafx.scene.control.MenuItem;
import javafx.scene.control.SeparatorMenuItem;
import javafx.scene.control.Button;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Tooltip;
import javafx.scene.control.ToggleButton;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.Region;
import javafx.scene.layout.Priority;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.stage.Stage;
import javafx.scene.input.Clipboard;
import javafx.scene.input.MouseEvent;

import java.util.Observable;
import java.util.Observer;

public class View implements EventHandler<ActionEvent>, Observer {

    private PaintModel paintModel;
    private final TextTool textTool;
    private PaintPanel paintPanel;
    private final TextBoxEditor textEditor;
    private ShapeChooserPanel shapeChooserPanel;

    // Edit menu items that are greyed out when they would do nothing.
    private MenuItem cutItem;
    private MenuItem copyItem;
    private MenuItem pasteItem;
    private MenuItem clearItem;
    private Button undoButton;
    private Button redoButton;
    private final Label cursorPosition = new Label("Cursor: —, — px");

    public View(PaintModel model, Stage stage) {
        this.paintModel = model;
        this.textTool = new TextTool(model);
        model.currentStyleProperty().addListener((observable, previous, current) -> {
            if (!previous.getColor().equals(current.getColor())) { textTool.setColour(current.getColor()); }
        });

        this.paintPanel = new PaintPanel(this.paintModel);
        this.textEditor = new TextBoxEditor(this.textTool, this.paintPanel);
        this.textTool.draftProperty().addListener(observable -> {
            this.paintPanel.update(model, null); updateEditMenu();
        });
        this.textTool.editingProperty().addListener(observable -> updateEditMenu());
        this.textEditor.getTextArea().selectedTextProperty().addListener(observable -> updateEditMenu());
        this.shapeChooserPanel = new ShapeChooserPanel(this);

            BorderPane root = new BorderPane();
            root.getStyleClass().add("paint-root");
            HBox ribbon = new HBox(this.shapeChooserPanel,
                    new DrawingSettingsPanel(this.paintModel, this.textTool));
            ToggleButton darkMode = new ToggleButton("Dark mode");
            darkMode.setId("darkModeToggle");
            darkMode.setAccessibleText("Dark mode");
            darkMode.setOnAction(event -> {
                root.getStyleClass().remove("dark-mode");
                if (darkMode.isSelected()) { root.getStyleClass().add("dark-mode"); }
                ToolIcons.refreshTheme(root, darkMode.isSelected());
            });
            VBox appearance = new VBox(darkMode);
            appearance.setAlignment(Pos.CENTER);
            appearance.setPadding(new Insets(8));
            ribbon.getChildren().add(appearance);
            ribbon.getStyleClass().add("paint-ribbon");
            ScrollPane ribbonScroller = new ScrollPane(ribbon);
            ribbonScroller.getStyleClass().add("ribbon-scroll");
            ribbonScroller.setFitToHeight(true);
            ribbonScroller.setHbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
            ribbonScroller.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
            ribbonScroller.setPrefHeight(116);
            ribbonScroller.setMinHeight(116);
            ribbonScroller.setMaxHeight(132);
            FlowPane viewControls = new FlowPane(18, 5,
                    new KeyboardControlsPanel(this.paintPanel.getKeyboardController()));
            viewControls.getStyleClass().add("view-controls");
            root.setTop(new VBox(createQuickAccessBar(), ribbonScroller, viewControls,
                    new TextSettingsPanel(this.textTool, this.textEditor)));
            root.setCenter(new CanvasViewport(this.paintPanel, this.textEditor));
            root.setBottom(createStatusBar());

            this.paintModel.addObserver(this);
            updateEditMenu();

            stage.setWidth(1440);
            stage.setHeight(820);
            Scene scene = new Scene(root);
            scene.addEventFilter(MouseEvent.MOUSE_MOVED, this::updateCursorPosition);
            scene.addEventFilter(MouseEvent.MOUSE_DRAGGED, this::updateCursorPosition);
            scene.addEventFilter(MouseEvent.MOUSE_PRESSED, this::updateCursorPosition);
            scene.setOnMouseExited(event -> cursorPosition.setText("Cursor: —, — px"));
            var stylesheet = View.class.getResource("paint.css");
            if (stylesheet != null) { scene.getStylesheets().add(stylesheet.toExternalForm()); }
            stage.setScene(scene);
            stage.setTitle("Paint");
            stage.show();
        }

    public TextTool getTextTool() {
        return textTool;
    }

    public PaintModel getPaintModel() {
        return this.paintModel;
    }

    public PaintPanel getPaintPanel() { return paintPanel; }

    private HBox createStatusBar() {
        cursorPosition.setId("cursorPosition");
        cursorPosition.setMinWidth(160);
        Label canvasSize = new Label();
        canvasSize.setId("canvasSize");
        canvasSize.textProperty().bind(Bindings.createStringBinding(
                () -> "Canvas: " + (int)Math.ceil(paintPanel.getDrawingWidth()) + " × "
                        + (int)Math.ceil(paintPanel.getDrawingHeight()) + " px",
                paintPanel.widthProperty(), paintPanel.heightProperty()));
        KeyboardDrawingController keyboard = paintPanel.getKeyboardController();
        keyboard.statusProperty().addListener((observable, previous, current) -> {
            if (keyboard.isEnabled() && paintPanel.isFocused()) {
                Point point = keyboard.getCursorPosition();
                showCursorPosition(point.x, point.y);
            }
        });
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox bar = new HBox(20, cursorPosition, canvasSize, spacer, new ZoomControlsPanel(paintPanel));
        bar.getStyleClass().add("bottom-status-bar");
        bar.setAlignment(Pos.CENTER_LEFT);
        return bar;
    }

    private void updateCursorPosition(MouseEvent event) {
        Node target = event.getTarget() instanceof Node node ? node : null;
        while (target != null && target != paintPanel.getParent()) { target = target.getParent(); }
        var point = paintPanel.sceneToLocal(event.getSceneX(), event.getSceneY());
        if (target != null && paintPanel.contains(point)) {
            showCursorPosition(point.getX() / paintPanel.getZoom(), point.getY() / paintPanel.getZoom());
        } else {
            cursorPosition.setText("Cursor: —, — px");
        }
    }

    private void showCursorPosition(double x, double y) {
        cursorPosition.setText("Cursor: " + (int)Math.floor(x) + ", " + (int)Math.floor(y) + " px");
    }

    private HBox createQuickAccessBar() {
        undoButton = new Button("Undo");
        undoButton.setId("undoButton");
        undoButton.setAccessibleText("Undo");
        undoButton.setTooltip(new Tooltip("Undo"));
        undoButton.getStyleClass().add("tool-button");
        undoButton.setOnAction(event -> executeCommand("Undo"));
        redoButton = new Button("Redo");
        redoButton.setId("redoButton");
        redoButton.setAccessibleText("Redo");
        redoButton.setTooltip(new Tooltip("Redo"));
        redoButton.getStyleClass().add("tool-button");
        redoButton.setOnAction(event -> executeCommand("Redo"));
        HBox header = new HBox(6, createMenuBar(), undoButton, redoButton);
        header.setAlignment(Pos.CENTER_LEFT);
        header.getStyleClass().add("quick-access");
        return header;
    }

    // ugly way to do this?
    /**
     * Passes the selected drawing strategy to the drawing surface.
     */
    public void setTool(DrawingTool tool) {
        this.textTool.commit();
        this.textTool.setSelected(tool == this.textTool);
        this.paintPanel.setTool(tool);
    }

    private MenuBar createMenuBar() {

        MenuBar menuBar = new MenuBar();
        menuBar.setId("mainMenuBar");
        Menu menu;
        MenuItem menuItem;

        // A menu for File

        menu = new Menu("File");

        menuItem = new MenuItem("New");
        menuItem.setOnAction(this);
        menu.getItems().add(menuItem);

        menuItem = new MenuItem("Open");
        menuItem.setOnAction(this);
        menu.getItems().add(menuItem);

        menuItem = new MenuItem("Save");
        menuItem.setOnAction(this);
        menu.getItems().add(menuItem);

        menu.getItems().add(new SeparatorMenuItem());

        menuItem = new MenuItem("Exit");
        menuItem.setOnAction(this);
        menu.getItems().add(menuItem);

        menuBar.getMenus().add(menu);

        // Another menu for Edit

        menu = new Menu("Edit");
        menu.setOnShowing(event -> updateEditMenu());

        cutItem = new MenuItem("Cut");
        cutItem.setOnAction(this);
        menu.getItems().add(cutItem);

        copyItem = new MenuItem("Copy");
        copyItem.setOnAction(this);
        menu.getItems().add(copyItem);

        pasteItem = new MenuItem("Paste");
        pasteItem.setOnAction(this);
        menu.getItems().add(pasteItem);

        menu.getItems().add(new SeparatorMenuItem());
        clearItem = new MenuItem("Clear");
        clearItem.setOnAction(this);
        menu.getItems().add(clearItem);

        menuBar.getMenus().add(menu);

        return menuBar;
    }

    /** Greys out Edit actions that would currently do nothing. */
    private void updateEditMenu() {
        if (clearItem == null) { return; }
        boolean editing = textTool.isEditing();
        boolean selectedText = !textEditor.getTextArea().getSelectedText().isEmpty();
        cutItem.setDisable(editing ? !selectedText : !paintModel.hasSelection());
        copyItem.setDisable(editing ? !selectedText : !paintModel.hasSelection());
        pasteItem.setDisable(editing ? !Clipboard.getSystemClipboard().hasString() : !paintModel.canPaste());
        if (undoButton != null) { undoButton.setDisable(editing ? !textTool.canUndoEdit() : !paintModel.canUndo()); }
        if (redoButton != null) { redoButton.setDisable(editing ? !textTool.canRedoEdit() : !paintModel.canRedo()); }
        clearItem.setDisable(!paintModel.canClear());
    }

    @Override
    public void update(Observable observable, Object argument) {
        updateEditMenu();
    }


    @Override
    public void handle(ActionEvent event) {
        executeCommand(((MenuItem)event.getSource()).getText());
    }

    public void executeCommand(String command) {
        if (textTool.isEditing()) {
            switch (command) {
                case "Undo" -> { textTool.undoEdit(); updateEditMenu(); return; }
                case "Redo" -> { textTool.redoEdit(); updateEditMenu(); return; }
                case "Cut" -> { textEditor.getTextArea().cut(); updateEditMenu(); return; }
                case "Copy" -> { textEditor.getTextArea().copy(); updateEditMenu(); return; }
                case "Paste" -> { textEditor.getTextArea().paste(); updateEditMenu(); return; }
                default -> textTool.commit();
            }
        }
        if (command.equals("Undo") || command.equals("Redo") || command.equals("Clear")) {
            paintPanel.getKeyboardController().cancelStroke();
            paintPanel.cancelDrawing();
        }
        switch (command) {
            case "Exit":
                Platform.exit();
                break;
            case "Undo":
                paintModel.undo();
                break;
            case "Redo":
                paintModel.redo();
                break;
            case "Clear":
                paintModel.clear();
                break;
            case "Cut":
                paintModel.cutSelected();
                break;
            case "Copy":
                paintModel.copySelected();
                break;
            case "Paste":
                paintModel.paste();
                break;
        }
    }

}
