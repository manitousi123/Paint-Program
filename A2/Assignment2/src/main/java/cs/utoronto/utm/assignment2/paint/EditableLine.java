package cs.utoronto.utm.assignment2.paint;

/** A shape whose two endpoints can be edited independently. */
public interface EditableLine extends Shape {
    Point getStart();
    Point getEnd();
    EditableLine withEndpoints(Point start, Point end);
}
