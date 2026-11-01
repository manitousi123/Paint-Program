module cs.utoronto.utm.assignment2 {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.compiler;


    opens cs.utoronto.utm.assignment2 to javafx.fxml;
    exports cs.utoronto.utm.assignment2.scribble;
    exports cs.utoronto.utm.assignment2.paint;


}