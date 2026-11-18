package cs.utoronto.utm.assignment2.paint;

import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.TextAlignment;
import java.util.Objects;

/** Formatting captured with a text box. A null background means transparent. */
public final class TextFormat {
    private final Font font;
    private final boolean underline;
    private final boolean strikethrough;
    private final TextAlignment alignment;
    private final Color background;

    public TextFormat(Font font, boolean underline, boolean strikethrough,
                      TextAlignment alignment, Color background) {
        this.font = Objects.requireNonNull(font);
        this.underline = underline;
        this.strikethrough = strikethrough;
        this.alignment = Objects.requireNonNull(alignment);
        this.background = background;
    }

    private static final double DEFAULT_FONT_SIZE = 24;

    public static TextFormat defaultFormat() {
        return new TextFormat(Font.font(DEFAULT_FONT_SIZE), false, false, TextAlignment.LEFT, null);
    }
    public Font getFont() { return font; }
    public boolean isUnderline() { return underline; }
    public boolean isStrikethrough() { return strikethrough; }
    public TextAlignment getAlignment() { return alignment; }
    public Color getBackground() { return background; }
    @Override
    public boolean equals(Object other) {
        return other instanceof TextFormat value && font.equals(value.font)
                && underline == value.underline && strikethrough == value.strikethrough
                && alignment == value.alignment && Objects.equals(background, value.background);
    }

    @Override
    public int hashCode() { return Objects.hash(font, underline, strikethrough, alignment, background); }
}
