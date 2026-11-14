package cs.utoronto.utm.assignment2.paint;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.scene.Scene;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuBar;
import javafx.scene.control.MenuItem;
import javafx.scene.control.SeparatorMenuItem;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.Observable;
import java.util.Observer;

public class View implements EventHandler<ActionEvent>, Observer {

    private PaintModel paintModel;
    private final TextTool textTool;
    private PaintPanel paintPanel;
    private ShapeChooserPanel shapeChooserPanel;

    // Edit menu items that are greyed out when they would do nothing.
    private MenuItem cutItem;
    private MenuItem copyItem;
    private MenuItem pasteItem;
    private MenuItem undoItem;
    private MenuItem redoItem;
    private MenuItem clearItem;

    public View(PaintModel model, Stage stage) {
        this.paintModel = model;
        this.textTool = new TextTool(model);

        this.paintPanel = new PaintPanel(this.paintModel);
        this.shapeChooserPanel = new ShapeChooserPanel(this);

            BorderPane root = new BorderPane();
            root.setTop(createMenuBar());
            root.setCenter(new CanvasViewport(this.paintPanel));
            root.setLeft(this.shapeChooserPanel);
            root.setBottom(new VBox(
                    new DrawingSettingsPanel(this.paintModel),
                    new TextSettingsPanel(this.textTool),
                    new KeyboardControlsPanel(this.paintPanel.getKeyboardController()),
                    new ZoomControlsPanel(this.paintPanel)));

            this.paintModel.addObserver(this);
            updateEditMenu();

            stage.setWidth(900);
            stage.setHeight(680);
            Scene scene = new Scene(root);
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

    // ugly way to do this?
    /**
     * Passes the selected drawing strategy to the drawing surface.
     */
    public void setTool(DrawingTool tool) {
        this.paintPanel.setTool(tool);
    }

    private MenuBar createMenuBar() {

        MenuBar menuBar = new MenuBar();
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
        undoItem = new MenuItem("Undo");
        undoItem.setOnAction(this);
        menu.getItems().add(undoItem);

        redoItem = new MenuItem("Redo");
        redoItem.setOnAction(this);
        menu.getItems().add(redoItem);

        menu.getItems().add(new SeparatorMenuItem());
        clearItem = new MenuItem("Clear");
        clearItem.setOnAction(this);
        menu.getItems().add(clearItem);

        menuBar.getMenus().add(menu);

        return menuBar;
    }

    /** Greys out Edit actions that would currently do nothing. */
    private void updateEditMenu() {
        cutItem.setDisable(!paintModel.hasSelection());
        copyItem.setDisable(!paintModel.hasSelection());
        pasteItem.setDisable(!paintModel.canPaste());
        undoItem.setDisable(!paintModel.canUndo());
        redoItem.setDisable(!paintModel.canRedo());
        clearItem.setDisable(!paintModel.canClear());
    }

    @Override
    public void update(Observable observable, Object argument) {
        updateEditMenu();
    }


    @Override
    public void handle(ActionEvent event) {
        System.out.println(((MenuItem) event.getSource()).getText());
        String command = ((MenuItem) event.getSource()).getText();
        System.out.println(command);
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