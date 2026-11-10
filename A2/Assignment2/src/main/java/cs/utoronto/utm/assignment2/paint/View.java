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
import javafx.stage.Stage;

import java.util.Observable;
import java.util.Observer;

public class View implements EventHandler<ActionEvent>, Observer {

        private PaintModel paintModel;
        private PaintPanel paintPanel;
        private ShapeChooserPanel shapeChooserPanel;

        // Edit menu items that are greyed out when they would do nothing.
        private MenuItem undoItem;
        private MenuItem redoItem;
        private MenuItem clearItem;

        public View(PaintModel model, Stage stage) {
                this.paintModel = model;

                this.paintPanel = new PaintPanel(this.paintModel);
                this.shapeChooserPanel = new ShapeChooserPanel(this);

                BorderPane root = new BorderPane();
                root.setTop(createMenuBar());
                root.setCenter(this.paintPanel);
                root.setLeft(this.shapeChooserPanel);
                root.setBottom(new DrawingSettingsPanel(this.paintModel));

                this.paintModel.addObserver(this);
                updateEditMenu();

                Scene scene = new Scene(root);
                stage.setScene(scene);
                stage.setTitle("Paint");
                stage.show();
        }

        public PaintModel getPaintModel() {
                return this.paintModel;
        }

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

                menuItem = new MenuItem("Cut");
                menuItem.setOnAction(this);
                menu.getItems().add(menuItem);

                menuItem = new MenuItem("Copy");
                menuItem.setOnAction(this);
                menu.getItems().add(menuItem);

                menuItem = new MenuItem("Paste");
                menuItem.setOnAction(this);
                menu.getItems().add(menuItem);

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
                }
        }

}