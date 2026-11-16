package cs.utoronto.utm.assignment2.paint;

import javafx.geometry.Bounds;
import javafx.geometry.BoundingBox;
import javafx.scene.SnapshotParameters;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.PixelFormat;
import javafx.scene.image.WritableImage;
import javafx.scene.paint.Color;
import javafx.scene.transform.Affine;
import javafx.scene.transform.NonInvertibleTransformException;
import java.util.Arrays;
import java.util.function.Consumer;

/**
 * A shape with an attached transparency mask. Its holes move with the object.
 * The mask alpha is how much of each pixel got erased (255 = all of it).
 * Erasing the same shape again adds to the mask instead of wrapping it again.
 */
public final class ErasedShape implements Shape {
    /** Extra space for thick lines that go outside the shape's bounds. */
    private static final int PADDING = DrawingStyle.MAX_LINE_WIDTH + 2;
    /** Pixel counts as erased for clicking once it's half erased. */
    private static final int ERASED_HIT_ALPHA = 128;
    private static final int OPAQUE = 255;

    private final Shape source;
    private final WritableImage mask;
    private final double maskX, maskY;
    /** The source drawn with the mask applied, this is what draw() uses. */
    private final Raster raster;
    /** True if everything got erased. */
    private final boolean empty;
    private record Raster(double x, double y, WritableImage image) {}

    private ErasedShape(Shape source, WritableImage mask, double maskX, double maskY) {
        this.source = source; this.mask = mask; this.maskX = maskX; this.maskY = maskY;
        raster = render(source);
        int width = (int)raster.image().getWidth(), height = (int)raster.image().getHeight();
        int[] pixels = pixels(raster.image());
        // lower each pixel's alpha by how much of it was erased
        boolean anyVisible = false;
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int index = y * width + x;
                int alpha = pixels[index] >>> 24;
                int erased = maskAlpha(raster.x() + x, raster.y() + y);
                alpha = (alpha * (OPAQUE - erased) + OPAQUE / 2) / OPAQUE;
                pixels[index] = alpha == 0 ? 0 : (pixels[index] & 0x00ffffff) | (alpha << 24);
                anyVisible |= alpha != 0;
            }
        }
        raster.image().getPixelWriter().setPixels(0, 0, width, height,
                PixelFormat.getIntArgbInstance(), pixels, 0, width);
        empty = !anyVisible;
    }

    public Shape getSource() { return source; }
    public boolean isEmpty() { return empty; }
    public ErasedShape withSource(Shape changed) { return new ErasedShape(changed, mask, maskX, maskY); }

    /**
     * Returns the same object when the stroke does not erase any painted pixels,
     * null if the whole shape got erased, otherwise the erased shape.
     */
    public static Shape erase(Shape shape, Bounds strokeBounds, Consumer<GraphicsContext> stroke) {
        Shape base = TransformedShape.sourceOf(shape);
        Affine transform = TransformedShape.transformOf(shape);
        Bounds bounds = paintBounds(base);
        if (!transform.transform(bounds).intersects(strokeBounds)) { return shape; }
        ErasedShape previous = base instanceof ErasedShape erased ? erased : null;
        double x = bounds.getMinX(), y = bounds.getMinY();
        double right = bounds.getMaxX(), bottom = bounds.getMaxY();
        if (previous != null) {
            x = Math.min(x, previous.maskX); y = Math.min(y, previous.maskY);
            right = Math.max(right, previous.maskX + previous.mask.getWidth());
            bottom = Math.max(bottom, previous.maskY + previous.mask.getHeight());
        }
        Canvas canvas = new Canvas(Math.ceil(right - x), Math.ceil(bottom - y));
        GraphicsContext graphics = canvas.getGraphicsContext2D();
        graphics.translate(-x, -y);
        if (previous != null) { graphics.drawImage(previous.mask, previous.maskX, previous.maskY); }
        try { graphics.transform(transform.createInverse()); }
        catch (NonInvertibleTransformException exception) { return shape; }
        stroke.accept(graphics);
        Shape original = previous == null ? base : previous.source;
        ErasedShape result = new ErasedShape(original, snapshot(canvas), x, y);
        WritableImage before = previous == null ? render(base).image() : previous.raster.image();
        if (Arrays.equals(pixels(before), pixels(result.raster.image()))) { return shape; }
        if (result.empty) { return null; }
        return transform.isIdentity() ? result : new TransformedShape(result, transform);
    }

    @Override
    public boolean autoSelectAfterCreation() { return source.autoSelectAfterCreation(); }

    @Override
    public Bounds getBounds() { return source.getBounds(); }

    @Override
    public boolean contains(Point point) {
        return maskAlpha(point.x, point.y) < ERASED_HIT_ALPHA && source.contains(point);
    }

    @Override
    public Shape copy(double dx, double dy) {
        return new ErasedShape(source.copy(dx, dy), mask, maskX + dx, maskY + dy);
    }

    @Override
    public void draw(GraphicsContext graphics) {
        graphics.drawImage(raster.image(), raster.x(), raster.y());
    }

    /** How erased the pixel at x, y is (0 to 255). */
    private int maskAlpha(double x, double y) {
        int px = (int)Math.floor(x - maskX), py = (int)Math.floor(y - maskY);
        return px < 0 || py < 0 || px >= mask.getWidth() || py >= mask.getHeight()
                ? 0 : mask.getPixelReader().getArgb(px, py) >>> 24;
    }
    /** Bounds including the line width. */
    private static Bounds paintBounds(Shape shape) {
        Bounds b = shape.getBounds();
        double x = Math.floor(b.getMinX()) - PADDING, y = Math.floor(b.getMinY()) - PADDING;
        return new BoundingBox(x, y, Math.max(1, Math.ceil(b.getMaxX()) + PADDING - x),
                Math.max(1, Math.ceil(b.getMaxY()) + PADDING - y));
    }
    private static Raster render(Shape shape) {
        Bounds b = paintBounds(shape);
        Canvas canvas = new Canvas(b.getWidth(), b.getHeight());
        canvas.getGraphicsContext2D().translate(-b.getMinX(), -b.getMinY());
        shape.draw(canvas.getGraphicsContext2D());
        return new Raster(b.getMinX(), b.getMinY(), snapshot(canvas));
    }
    private static WritableImage snapshot(Canvas canvas) {
        SnapshotParameters parameters = new SnapshotParameters();
        parameters.setFill(Color.TRANSPARENT);
        return canvas.snapshot(parameters, null);
    }
    private static int[] pixels(WritableImage image) {
        int width = (int)image.getWidth(), height = (int)image.getHeight();
        int[] pixels = new int[width * height];
        image.getPixelReader().getPixels(0, 0, width, height,
                PixelFormat.getIntArgbInstance(), pixels, 0, width);
        return pixels;
    }
}
