package cs.utoronto.utm.assignment2.paint;
import javafx.scene.canvas.Canvas;
import javafx.event.EventHandler;
import javafx.event.EventType;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.MouseEvent;
import javafx.scene.paint.Color;

import java.util.ArrayList;
import java.util.Observable;
import java.util.Observer;

public class PaintPanel extends Canvas implements EventHandler<MouseEvent>, Observer {
    private String mode="Circle";
    private PaintModel model;
    private Rectangle rectangle;
    public Circle circle; // This is VERY UGLY, should somehow fix this!!

    public PaintPanel(PaintModel model) {
        super(300, 300);
        this.model=model;
        this.model.addObserver(this);

        this.addEventHandler(MouseEvent.MOUSE_PRESSED, this);
        this.addEventHandler(MouseEvent.MOUSE_RELEASED, this);
        this.addEventHandler(MouseEvent.MOUSE_MOVED, this);
        this.addEventHandler(MouseEvent.MOUSE_CLICKED, this);
        this.addEventHandler(MouseEvent.MOUSE_DRAGGED, this);
    }
    /**
     *  Controller aspect of this
     */
    public void setMode(String mode){
        this.mode=mode;
        this.rectangle = null;//new
        this.redraw();//new
        System.out.println(this.mode);
    }

    @Override
    public void handle(MouseEvent mouseEvent) {
        // Later when we learn about inner classes...
        // https://docs.oracle.com/javafx/2/events/DraggablePanelsExample.java.htm

        EventType<MouseEvent> mouseEventType = (EventType<MouseEvent>) mouseEvent.getEventType();

        // "Circle", "Rectangle", "Square", "Squiggle", "Polyline"
        switch(this.mode){
            case "Circle":
                if(mouseEventType.equals(MouseEvent.MOUSE_PRESSED)) {
                    System.out.println("Started Circle");
                     Point centre = new Point(mouseEvent.getX(), mouseEvent.getY());
                        this.circle=new Circle(centre, 0);
                } else if (mouseEventType.equals(MouseEvent.MOUSE_DRAGGED)) {
                    if (this.circle != null) {
                        double dx = mouseEvent.getX() - this.circle.getCentre().x;
                        double dy = mouseEvent.getY() - this.circle.getCentre().y;
                        this.circle.setRadius(Math.hypot(dx, dy));
                        this.redraw();
                    }
                } else if (mouseEventType.equals(MouseEvent.MOUSE_MOVED)) {

                } else if (mouseEventType.equals(MouseEvent.MOUSE_RELEASED)) {
                    if(this.circle!=null){
                            double dx = mouseEvent.getX() - this.circle.getCentre().x;
                            double dy = mouseEvent.getY() - this.circle.getCentre().y;
                            this.circle.setRadius(Math.sqrt(dx * dx + dy * dy));
                            this.model.addCircle(this.circle);
                            this.circle=null;
                        }
                }

                break;
            case "Rectangle":
                if(mouseEventType.equals(MouseEvent.MOUSE_PRESSED)) {
                    System.out.println("Started Rectangle");
                    Point c = new Point(mouseEvent.getX(), mouseEvent.getY());
                    this.rectangle = new Rectangle(c, c);
                    this.redraw(); // new
                } else if (mouseEventType.equals(MouseEvent.MOUSE_DRAGGED)) {
                    if (this.rectangle != null) { //new line 81-85
                        Point c = new Point(mouseEvent.getX(), mouseEvent.getY());
                        this.rectangle.setC2(c);
                        this.redraw();
                    }
                } else if (mouseEventType.equals(MouseEvent.MOUSE_MOVED)) {

                } else if (mouseEventType.equals(MouseEvent.MOUSE_RELEASED)) {
                    if (this.rectangle != null){
                        Point c = new Point(mouseEvent.getX(), mouseEvent.getY());
                        this.rectangle.setC2(c);
                        this.model.addRectangle(this.rectangle);
                        this.rectangle = null;
                        this.redraw(); //new
                    }
                }
                    break;
            case "Square": break;
            case "Squiggle":
                if (mouseEventType.equals(MouseEvent.MOUSE_DRAGGED)) {
                    this.model.addPoint(new Point(mouseEvent.getX(), mouseEvent.getY()));
                }
                // each mouse press stars a new squiggle!
                if (mouseEventType.equals(MouseEvent.MOUSE_PRESSED)) {
                    this.model.toSquiggle();
                }
                break;
            case "Polyline": break;
            default: break;
        }
    }
    @Override
    public void update(Observable o, Object arg) {
        redraw();
    }

    private void redraw(){
        GraphicsContext g2d = this.getGraphicsContext2D();
        g2d.clearRect(0, 0, this.getWidth(), this.getHeight());

        // Draw Lines
        ArrayList<Point> points = this.model.getPoints();
        g2d.setFill(Color.RED);
        for (int i = 0; i < points.size() - 1; i++) {
            Point p1 = points.get(i);
            Point p2 = points.get(i + 1);
            // skipping points including null cause new squiggle
            if (p1 != null && p2 != null) {
                g2d.strokeLine(p1.x, p1.y, p2.x, p2.y);
            }
        }

        // Draw Circles
        g2d.setFill(Color.GREEN);
        for (Circle c : this.model.getCircles()) {
            double x = c.getCentre().x;
            double y = c.getCentre().y;
            double r = c.getRadius();
            g2d.fillOval(x - r, y - r, 2 * r, 2 * r);
        }

        // Preview of the circle currently being dragged
        if (this.circle != null) {
            double r = this.circle.getRadius();
            g2d.setStroke(Color.BLACK);
            g2d.strokeOval(this.circle.getCentre().x - r,
                    this.circle.getCentre().y - r, 2 * r, 2 * r);
        }

        // Draw Rectangles
        ArrayList<Rectangle> rectangles = this.model.getRectangles();
        g2d.setFill(Color.PURPLE);
        for (Rectangle r : rectangles) {
            double x = r.getC1().x;
            double y = r.getC1().y;
            double w = r.getC2().x - r.getC1().x;
            double h = r.getC2().y - r.getC1().y;
            // keep the width and height positive, whichever way the user dragged
            if (w < 0) {
                x = r.getC2().x;
                w = -w;
            }
            if (h < 0) {
                y = r.getC2().y;
                h = -h;
            }
            g2d.fillRect(x, y, w, h);
        }
        // Display the rectangle currently being dragged. New addition
        if (this.rectangle != null) {
            Point c1 = this.rectangle.getC1();
            Point c2 = this.rectangle.getC2();

            double x = Math.min(c1.x, c2.x);
            double y = Math.min(c1.y, c2.y);
            double width = Math.abs(c2.x - c1.x);
            double height = Math.abs(c2.y - c1.y);

            g2d.setFill(Color.PURPLE);
            g2d.fillRect(x, y, width, height);
        }
    }
}
