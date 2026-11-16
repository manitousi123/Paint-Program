package cs.utoronto.utm.assignment2.paint;

import javafx.application.Application;
import javafx.stage.Stage;

/** Starts the paint program. Makes the model and the view (see finalArchitecture/architecture.txt). */
public class Paint extends Application {
        public static void main(String[] args) {
                launch(args);
        }

        @Override
        public void start(Stage stage) {
                new View(new PaintModel(), stage);
        }
}
