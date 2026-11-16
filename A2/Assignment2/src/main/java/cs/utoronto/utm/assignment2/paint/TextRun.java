package cs.utoronto.utm.assignment2.paint;

import java.util.Objects;

/** One consecutive piece of text with the same character formatting. */
public record TextRun(String text, TextFormat format, DrawingStyle style) {
    public TextRun {
        Objects.requireNonNull(text);
        Objects.requireNonNull(format);
        Objects.requireNonNull(style);
    }

    public TextRun withText(String value) { return new TextRun(value, format, style); }

    public boolean sameStyle(TextRun other) {
        return format.equals(other.format) && style.getColor().equals(other.style.getColor())
                && style.isFilled() == other.style.isFilled()
                && style.getLineWidth() == other.style.getLineWidth();
    }
}
