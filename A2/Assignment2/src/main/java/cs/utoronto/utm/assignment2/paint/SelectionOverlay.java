package cs.utoronto.utm.assignment2.paint;

import javafx.geometry.Bounds;
import javafx.geometry.Point2D;
import javafx.scene.Cursor;
import javafx.scene.input.KeyCode;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.Rectangle;
import javafx.scene.transform.Affine;
import javafx.scene.transform.NonInvertibleTransformException;
import javafx.scene.transform.Rotate;
import java.util.Observable;
import java.util.Observer;

/** Object controls: endpoint handles for lines, box handles for other shapes. */
public class SelectionOverlay extends Pane implements Observer {
    private final PaintModel model;
    private final PaintPanel panel;
    private final Polygon frame = new Polygon();
    private final Line stem = new Line();
    private final Circle rotate = new Circle(5);
    private final Rectangle[] handles = new Rectangle[8];
    private final Line endpointBody = new Line();
    private final Rectangle[] endpoints = new Rectangle[2];
    private final int[] horizontal = {-1, 0, 1, 1, 1, 0, -1, -1};
    private final int[] vertical = {-1, -1, -1, 0, 1, 1, 1, 0};
    private Shape original, preview;
    private Point2D start;
    private int activeHandle;

    public SelectionOverlay(PaintModel model, PaintPanel panel) {
        this.model = model; this.panel = panel;
        setId("selectionOverlay");
        setManaged(false); setPickOnBounds(false); setFocusTraversable(true);
        frame.setManaged(false);
        frame.setFill(Color.TRANSPARENT); frame.setStroke(Color.DODGERBLUE);
        frame.getStrokeDashArray().setAll(4.0, 4.0);
        frame.setCursor(Cursor.MOVE);
        stem.setManaged(false); stem.setMouseTransparent(true); stem.setStroke(Color.DODGERBLUE);
        rotate.setId("shapeRotate"); rotate.setManaged(false);
        rotate.setFill(Color.WHITE); rotate.setStroke(Color.DODGERBLUE); rotate.setCursor(Cursor.CROSSHAIR);
        rotate.setAccessibleText("Rotate selected object; hold Shift to snap to 15 degrees");
        getChildren().addAll(frame, stem, rotate);
        wire(frame, -1); wire(rotate, 8);
        endpointBody.setManaged(false);
        endpointBody.setId("lineSelectionBody");
        endpointBody.setStroke(Color.TRANSPARENT); endpointBody.setStrokeWidth(12);
        endpointBody.setCursor(Cursor.MOVE);
        wire(endpointBody, -1); getChildren().add(endpointBody);
        String[] names = {"NW", "N", "NE", "E", "SE", "S", "SW", "W"};
        Cursor[] cursors = {Cursor.NW_RESIZE, Cursor.N_RESIZE, Cursor.NE_RESIZE, Cursor.E_RESIZE,
                Cursor.SE_RESIZE, Cursor.S_RESIZE, Cursor.SW_RESIZE, Cursor.W_RESIZE};
        for (int i = 0; i < handles.length; i++) {
            Rectangle handle = new Rectangle(8, 8, Color.WHITE);
            handle.setId("shapeResize" + names[i]); handle.setManaged(false);
            handle.setStroke(Color.DODGERBLUE); handle.setCursor(cursors[i]);
            handle.setAccessibleText("Resize selected object " + names[i]);
            handles[i] = handle; wire(handle, i); getChildren().add(handle);
        }
        for (int i = 0; i < endpoints.length; i++) {
            Rectangle handle = new Rectangle(8, 8, Color.WHITE);
            handle.setId(i == 0 ? "lineEndpointStart" : "lineEndpointEnd");
            handle.setAccessibleText(i == 0 ? "Move line start" : "Move line end");
            handle.setManaged(false); handle.setStroke(Color.DODGERBLUE); handle.setCursor(Cursor.MOVE);
            endpoints[i] = handle; wire(handle, 9 + i); getChildren().add(handle);
        }
        setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ESCAPE) { cancel(); panel.requestFocus(); event.consume(); }
            else if (event.getCode() == KeyCode.DELETE && original == null) {
                model.removeShape(model.getSelected()); event.consume();
            }
        });
        sceneProperty().addListener((observable, oldScene, scene) -> {
            if (scene != null) {
                scene.windowProperty().addListener((obs, oldWindow, window) -> {
                    if (window != null) {
                        window.focusedProperty().addListener((o, was, focused) -> { if (!focused) { cancel(); } });
                    }
                });
            }
        });
        model.addObserver(this);
        panel.widthProperty().addListener(observable -> refresh());
        panel.heightProperty().addListener(observable -> refresh());
        refresh();
    }

    private void wire(javafx.scene.Node control, int handle) {
        control.setOnMousePressed(event -> {
            if (event.getButton() != MouseButton.PRIMARY || model.getSelected() == null) { return; }
            if (handle == -1 && panel.isTextTool()
                    && TextTool.textSource(model.getSelected()) != null) {
                Point2D p = pointer(event);
                panel.startDrawing(new Point(p.getX(), p.getY()));
                panel.finishDrawing(new Point(p.getX(), p.getY()));
                event.consume(); return;
            }
            panel.getKeyboardController().cancelStroke();
            requestFocus(); original = model.getSelected(); preview = original;
            activeHandle = handle; start = pointer(event); event.consume();
        });
        control.setOnMouseDragged(event -> {
            if (original == null) { return; }
            preview = transform(pointer(event), event.isShiftDown());
            panel.previewTransform(original, preview); refresh(); event.consume();
        });
        control.setOnMouseReleased(event -> {
            if (original == null || event.getButton() != MouseButton.PRIMARY) { return; }
            Shape before = original;
            Shape after = transform(pointer(event), event.isShiftDown());
            original = null; preview = null;
            panel.previewTransform(null, null);
            if (after != before) { model.replaceShape(before, after); }
            refresh(); panel.requestFocus(); event.consume();
        });
    }

    private Point2D pointer(MouseEvent event) {
        Point2D local = panel.sceneToLocal(event.getSceneX(), event.getSceneY());
        return panel.canvasToDrawing(local.getX(), local.getY());
    }

    private Shape transform(Point2D point, boolean snap) {
        if (point.distance(start) < .001) { return original; }
        if (activeHandle >= 9) { return editEndpoint(point, activeHandle - 9); }
        Shape source = TransformedShape.sourceOf(original);
        Affine transform = TransformedShape.transformOf(original);
        Bounds b = TransformedShape.selectionBounds(original);
        try {
            if (activeHandle == -1) {
                transform.prependTranslation(point.getX() - start.getX(), point.getY() - start.getY());
            } else if (activeHandle == 8) {
                Point2D centre = transform.transform(b.getCenterX(), b.getCenterY());
                double angle = Math.toDegrees(Math.atan2(point.getY() - centre.getY(), point.getX() - centre.getX())
                        - Math.atan2(start.getY() - centre.getY(), start.getX() - centre.getX()));
                if (snap) { angle = Math.rint(angle / 15) * 15; }
                transform.prepend(new Rotate(angle, centre.getX(), centre.getY()));
            } else {
                Point2D local = transform.inverseTransform(point);
                Point2D pressed = transform.inverseTransform(start);
                int hx = horizontal[activeHandle], hy = vertical[activeHandle];
                double fixedX = hx < 0 ? b.getMaxX() : hx > 0 ? b.getMinX() : b.getCenterX();
                double fixedY = hy < 0 ? b.getMaxY() : hy > 0 ? b.getMinY() : b.getCenterY();
                double sx = hx == 0 ? 1 : Math.max(.02, (local.getX() - fixedX) / (pressed.getX() - fixedX));
                double sy = hy == 0 ? 1 : Math.max(.02, (local.getY() - fixedY) / (pressed.getY() - fixedY));
                if (snap && hx != 0 && hy != 0) { sx = sy = Math.max(sx, sy); }
                transform.appendScale(sx, sy, fixedX, fixedY);
            }
        } catch (NonInvertibleTransformException exception) { return original; }
        return new TransformedShape(source, transform);
    }

    private EditableLine lineSource(Shape shape) {
        Shape source = TransformedShape.sourceOf(shape);
        if (source instanceof ErasedShape erased) { source = erased.getSource(); }
        return source instanceof EditableLine line ? line : null;
    }

    private Shape editEndpoint(Point2D point, int endpoint) {
        EditableLine line = lineSource(original);
        if (line == null) { return original; }
        Shape source = TransformedShape.sourceOf(original);
        Affine transform = TransformedShape.transformOf(original);
        Point a = line.getStart(), b = line.getEnd();
        Point2D worldA = transform.transform(a.x, a.y), worldB = transform.transform(b.x, b.y);
        Point2D moved = (endpoint == 0 ? worldA : worldB).add(point.subtract(start));
        double length = Math.hypot(b.x - a.x, b.y - a.y);
        if (source instanceof ErasedShape && length > .000001) {
            // Move the mask with the line, keeping erased parts at the same distance along it.
            Point2D nextA = endpoint == 0 ? moved : worldA;
            Point2D nextB = endpoint == 1 ? moved : worldB;
            double ux = (b.x - a.x) / length, uy = (b.y - a.y) / length;
            Point2D along = nextB.subtract(nextA).multiply(1 / length);
            Point2D oldDirection = worldB.subtract(worldA);
            Point2D oldAcross = transform.deltaTransform(-uy, ux);
            double thickness = oldDirection.magnitude() > .000001
                    ? Math.abs(oldDirection.normalize().getX() * oldAcross.getY()
                            - oldDirection.normalize().getY() * oldAcross.getX())
                    : oldAcross.magnitude();
            Point2D direction = nextB.subtract(nextA);
            if (direction.magnitude() < .000001) { direction = oldDirection; }
            if (direction.magnitude() < .000001) { direction = new Point2D(ux, uy); }
            direction = direction.normalize();
            double sign = transform.determinant() < 0 ? -1 : 1;
            Point2D across = new Point2D(-direction.getY(), direction.getX()).multiply(thickness * sign);
            double xx = along.getX() * ux - across.getX() * uy;
            double xy = along.getX() * uy + across.getX() * ux;
            double yx = along.getY() * ux - across.getY() * uy;
            double yy = along.getY() * uy + across.getY() * ux;
            Affine changed = new Affine(xx, xy, nextA.getX() - xx * a.x - xy * a.y,
                    yx, yy, nextA.getY() - yx * a.x - yy * a.y);
            return new TransformedShape(source, changed);
        }
        try {
            Point2D local = transform.inverseTransform(moved);
            Point changed = new Point(local.getX(), local.getY());
            Shape edited = line.withEndpoints(endpoint == 0 ? changed : a, endpoint == 1 ? changed : b);
            if (source instanceof ErasedShape erased) { edited = erased.withSource(edited); }
            return transform.isIdentity() ? edited : new TransformedShape(edited, transform);
        } catch (NonInvertibleTransformException exception) { return original; }
    }

    public void cancel() {
        original = null; preview = null;
        panel.previewTransform(null, null); refresh();
    }

    public void refresh() {
        resize(panel.getWidth(), panel.getHeight());
        Shape selected = preview != null ? preview : model.getSelected();
        boolean visible = selected != null && !panel.isEditingShape(selected);
        setVisible(visible);
        if (!visible) { return; }
        EditableLine line = lineSource(selected);
        boolean endpointControls = line != null;
        frame.setVisible(!endpointControls); stem.setVisible(!endpointControls); rotate.setVisible(!endpointControls);
        for (Rectangle handle : handles) { handle.setVisible(!endpointControls); }
        endpointBody.setVisible(endpointControls);
        for (Rectangle handle : endpoints) { handle.setVisible(endpointControls); }
        Affine transform = TransformedShape.transformOf(selected);
        if (endpointControls) {
            Point[] points = {line.getStart(), line.getEnd()};
            Point2D[] screen = new Point2D[2];
            for (int i = 0; i < points.length; i++) {
                Point2D point = transform.transform(points[i].x, points[i].y);
                screen[i] = panel.drawingToCanvas(point.getX(), point.getY());
                endpoints[i].setX(screen[i].getX() - 4); endpoints[i].setY(screen[i].getY() - 4);
            }
            endpointBody.setStartX(screen[0].getX()); endpointBody.setStartY(screen[0].getY());
            endpointBody.setEndX(screen[1].getX()); endpointBody.setEndY(screen[1].getY());
            return;
        }
        Bounds b = TransformedShape.selectionBounds(selected);
        frame.getPoints().clear();
        for (int i : new int[]{0, 2, 4, 6}) {
            Point2D p = screenPosition(transform, b, horizontal[i], vertical[i]);
            frame.getPoints().addAll(p.getX(), p.getY());
        }
        for (int i = 0; i < handles.length; i++) {
            Point2D p = screenPosition(transform, b, horizontal[i], vertical[i]);
            handles[i].setX(p.getX() - 4); handles[i].setY(p.getY() - 4);
        }
        Point2D top = screenPosition(transform, b, 0, -1);
        Point2D centre = screenPosition(transform, b, 0, 0);
        Point2D direction = top.subtract(centre).normalize();
        Point2D knob = top.add(direction.multiply(24));
        stem.setStartX(top.getX()); stem.setStartY(top.getY());
        stem.setEndX(knob.getX()); stem.setEndY(knob.getY());
        rotate.setCenterX(knob.getX()); rotate.setCenterY(knob.getY());
    }
    private Point2D screenPosition(Affine transform, Bounds b, int x, int y) {
        Point2D point = transform.transform(b.getMinX() + (x + 1) * b.getWidth() / 2,
                b.getMinY() + (y + 1) * b.getHeight() / 2);
        return panel.drawingToCanvas(point.getX(), point.getY());
    }
    @Override
    public void update(Observable observable, Object argument) {
        if (original != null && model.getSelected() != original) { cancel(); }
        refresh();
    }
}
