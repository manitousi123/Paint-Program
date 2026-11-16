package cs.utoronto.utm.assignment2.paint;

import javafx.scene.image.PixelFormat;
import javafx.scene.image.WritableImage;
import javafx.scene.paint.Color;
import java.util.ArrayDeque;
import java.util.Deque;

/** Bucket fill of a connected area, stored as one undoable pixel patch. */
public class FillTool implements DrawingTool {
    private final PaintModel model;
    private final PaintPanel panel;

    public FillTool(PaintModel model, PaintPanel panel) { this.model = model; this.panel = panel; }

    @Override
    public boolean completesOnPress() { return true; }

    /**
     * Flood fill using scanlines. For each seed we fill the whole row left and right, then add
     * seeds for the rows above and below. Filled pixels get marked so we don't visit them again.
     * Only the box around the filled area is saved.
     */
    @Override
    public void mousePressed(Point point) {
        Color colour = model.getCurrentStyle().getColor();
        if (colour.getOpacity() == 0) { return; }
        WritableImage image = panel.renderArtwork();
        int width = (int)image.getWidth(), height = (int)image.getHeight();
        var bounds = panel.getDrawingBounds();
        int x = Math.max(0, Math.min(width - 1, (int)Math.floor(point.x - bounds.getMinX())));
        int y = Math.max(0, Math.min(height - 1, (int)Math.floor(point.y - bounds.getMinY())));
        int[] source = new int[width * height];
        image.getPixelReader().getPixels(0, 0, width, height, PixelFormat.getIntArgbInstance(), source, 0, width);
        int target = source[y * width + x];
        // colour as an ARGB int, same format as the pixels
        int replacement = ((int)Math.round(colour.getOpacity() * 255) << 24)
                | ((int)Math.round(colour.getRed() * 255) << 16)
                | ((int)Math.round(colour.getGreen() * 255) << 8)
                | (int)Math.round(colour.getBlue() * 255);
        if (target == replacement) { return; }
        int[] paint = new int[source.length];
        int visited = target ^ 0x01000000; // marks a pixel as done
        int minX = width, minY = height, maxX = 0, maxY = 0;
        Deque<Integer> seeds = new ArrayDeque<>();
        seeds.push(y * width + x);
        while (!seeds.isEmpty()) {
            int seed = seeds.pop();
            if (source[seed] != target) { continue; }
            int row = seed / width, left = seed % width, right = left;
            while (left > 0 && source[row * width + left - 1] == target) { left--; }
            while (right + 1 < width && source[row * width + right + 1] == target) { right++; }
            boolean above = false, below = false;
            for (int column = left; column <= right; column++) {
                int index = row * width + column;
                source[index] = visited;
                paint[index] = replacement;
                boolean nextAbove = row > 0 && source[index - width] == target;
                boolean nextBelow = row + 1 < height && source[index + width] == target;
                if (nextAbove && !above) { seeds.push(index - width); }
                if (nextBelow && !below) { seeds.push(index + width); }
                above = nextAbove;
                below = nextBelow;
            }
            minX = Math.min(minX, left); maxX = Math.max(maxX, right);
            minY = Math.min(minY, row); maxY = Math.max(maxY, row);
        }
        int patchWidth = maxX - minX + 1, patchHeight = maxY - minY + 1;
        int[] patch = new int[patchWidth * patchHeight];
        for (int row = 0; row < patchHeight; row++) {
            System.arraycopy(paint, (minY + row) * width + minX, patch, row * patchWidth, patchWidth);
        }
        WritableImage filled = new WritableImage(patchWidth, patchHeight);
        filled.getPixelWriter().setPixels(0, 0, patchWidth, patchHeight,
                PixelFormat.getIntArgbInstance(), patch, 0, patchWidth);
        model.addShape(new RasterShape(minX + bounds.getMinX(), minY + bounds.getMinY(), filled));
    }
}
