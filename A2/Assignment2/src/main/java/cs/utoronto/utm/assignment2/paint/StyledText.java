package cs.utoronto.utm.assignment2.paint;

import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;
import javafx.scene.text.TextFlow;
import javafx.scene.paint.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.function.UnaryOperator;

/** Immutable styled text. Edits split runs and join neighbouring matching runs. */
public final class StyledText {
    private final List<TextRun> runs;
    private final String text;

    public StyledText(List<TextRun> values) {
        List<TextRun> normalized = new ArrayList<>();
        StringBuilder plain = new StringBuilder();
        for (TextRun run : values) {
            if (run.text().isEmpty()) { continue; }
            plain.append(run.text());
            int last = normalized.size() - 1;
            if (last >= 0 && normalized.get(last).sameStyle(run)) {
                TextRun previous = normalized.get(last);
                normalized.set(last, previous.withText(previous.text() + run.text()));
            } else { normalized.add(run); }
        }
        runs = List.copyOf(normalized);
        text = plain.toString();
    }

    public static StyledText of(String text, TextFormat format, DrawingStyle style) {
        return new StyledText(List.of(new TextRun(text, format, style)));
    }

    public String getText() { return text; }

    /** The run at index (the last run if index is past the end). */
    public TextRun runAt(int index) {
        int position = 0;
        for (TextRun run : runs) {
            position += run.text().length();
            if (index < position) { return run; }
        }
        return runs.isEmpty() ? null : runs.get(runs.size() - 1);
    }

    /** The runs between from and to. */
    private List<TextRun> slice(int from, int to) {
        List<TextRun> result = new ArrayList<>();
        int position = 0;
        for (TextRun run : runs) {
            int start = Math.max(0, from - position);
            int end = Math.min(run.text().length(), to - position);
            if (start < end) { result.add(run.withText(run.text().substring(start, end))); }
            position += run.text().length();
        }
        return result;
    }

    /** Replaces the text from..to with value. */
    public StyledText replace(int from, int to, String value, TextFormat format, DrawingStyle style) {
        List<TextRun> result = slice(0, from);
        result.add(new TextRun(value, format, style));
        result.addAll(slice(to, text.length()));
        return new StyledText(result);
    }

    /** Applies change to the runs from..to. */
    public StyledText format(int from, int to, UnaryOperator<TextRun> change) {
        List<TextRun> result = slice(0, from);
        for (TextRun run : slice(from, to)) { result.add(change.apply(run)); }
        result.addAll(slice(to, text.length()));
        return new StyledText(result);
    }

    /** TextFlow of this text wrapped to width. */
    public TextFlow createFlow(double width, TextAlignment alignment) {
        TextFlow flow = new TextFlow();
        fill(flow);
        flow.setTextAlignment(alignment);
        flow.setPrefWidth(width);
        flow.resize(width, flow.prefHeight(width));
        flow.layout();
        return flow;
    }

    /** Puts one Text node per run into flow. */
    public void fill(TextFlow flow) {
        flow.getChildren().clear();
        for (TextRun run : runs) {
            Text node = new Text(run.text());
            node.setFont(run.format().getFont());
            node.setUnderline(run.format().isUnderline());
            node.setStrikethrough(run.format().isStrikethrough());
            node.setFill(run.style().isFilled() ? run.style().getColor() : Color.TRANSPARENT);
            if (!run.style().isFilled()) {
                node.setStroke(run.style().getColor());
                node.setStrokeWidth(run.style().getLineWidth());
            }
            node.setMouseTransparent(true);
            flow.getChildren().add(node);
        }
    }
}
