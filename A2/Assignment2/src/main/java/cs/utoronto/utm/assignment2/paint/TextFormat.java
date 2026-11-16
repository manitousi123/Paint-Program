package cs.utoronto.utm.assignment2.paint;

import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.FontPosture;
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
    /**
     * Apply only settings changed by this toolbar action.
     * e.g. clicking bold on mixed text shouldn't reset everyone's font size.
     */
    public TextFormat changedFrom(TextFormat previous, TextFormat next) {
        Font changedFont = Font.font(previous.font.getFamily().equals(next.font.getFamily())
                        ? font.getFamily() : next.font.getFamily(),
                (bold(previous.font) == bold(next.font) ? bold(font) : bold(next.font))
                        ? FontWeight.BOLD : FontWeight.NORMAL,
                (italic(previous.font) == italic(next.font) ? italic(font) : italic(next.font))
                        ? FontPosture.ITALIC : FontPosture.REGULAR,
                previous.font.getSize() == next.font.getSize() ? font.getSize() : next.font.getSize());
        return new TextFormat(changedFont,
                previous.underline == next.underline ? underline : next.underline,
                previous.strikethrough == next.strikethrough ? strikethrough : next.strikethrough,
                next.alignment, next.background);
    }

    private static boolean bold(Font font) {
        return font.getStyle().toLowerCase(java.util.Locale.ROOT).contains("bold");
    }
    private static boolean italic(Font font) {
        String style = font.getStyle().toLowerCase(java.util.Locale.ROOT);
        return style.contains("italic") || style.contains("oblique");
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof TextFormat value && font.equals(value.font)
                && underline == value.underline && strikethrough == value.strikethrough
                && alignment == value.alignment && Objects.equals(background, value.background);
    }

    @Override
    public int hashCode() { return Objects.hash(font, underline, strikethrough, alignment, background); }
}
