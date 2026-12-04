package ca.bcit.comp2522.termproject.mygame.ui;

import javafx.scene.control.Button;
import javafx.scene.control.Label;

/**
 * Shared look of MyGame's menu screens, so every screen uses the same
 * colours and fonts, plus small helpers for making labels and buttons.
 *
 * Buttons are made non-focusable: otherwise a button clicked between
 * fights would keep the keyboard focus, and pressing Space to dodge in
 * the next fight would press the button instead.
 *
 * @author Connor Whitesell
 * @version 1.0
 */
public final class UiStyles
{
    /**
     * A dark, slightly see-through panel.
     */
    public static final String PANEL =
        "-fx-background-color: rgba(12, 14, 20, 0.95); -fx-border-color: #3a4256; " +
        "-fx-border-width: 2; -fx-padding: 20 28 20 28;";

    /**
     * Big headings.
     */
    public static final String TITLE =
        "-fx-text-fill: white; -fx-font-size: 28px; -fx-font-weight: bold;";

    /**
     * Section headings.
     */
    public static final String HEADING =
        "-fx-text-fill: #ffb057; -fx-font-size: 17px; -fx-font-weight: bold;";

    /**
     * Normal text.
     */
    public static final String TEXT = "-fx-text-fill: #e6e9f0; -fx-font-size: 15px;";

    /**
     * Small, quieter text.
     */
    public static final String SMALL = "-fx-text-fill: #aab3c5; -fx-font-size: 13px;";

    /**
     * Normal buttons.
     */
    public static final String BUTTON =
        "-fx-background-color: #2a3346; -fx-text-fill: white; -fx-font-size: 15px; " +
        "-fx-border-color: #55607a; -fx-padding: 6 18 6 18; -fx-cursor: hand;";

    /**
     * Reward cards.
     */
    public static final String CARD =
        "-fx-background-color: #1e2433; -fx-border-color: #55607a; -fx-border-width: 2; " +
        "-fx-padding: 10; -fx-cursor: hand;";

    /**
     * The reward card that was picked.
     */
    public static final String CARD_CHOSEN =
        "-fx-background-color: #2b3a2a; -fx-border-color: #7cfc9a; -fx-border-width: 2; -fx-padding: 10;";

    private UiStyles()
    {
    }

    /**
     * @param text  the text
     * @param style one of the styles above
     * @return a label that wraps long text
     */
    public static Label label(final String text,
                              final String style)
    {
        final Label label;

        label = new Label(text);
        label.setStyle(style);
        label.setWrapText(true);

        return label;
    }

    /**
     * @param text   the button text
     * @param action what happens when it is clicked
     * @return a non-focusable button
     */
    public static Button button(final String   text,
                                final Runnable action)
    {
        final Button button;

        button = new Button(text);
        button.setStyle(BUTTON);
        button.setFocusTraversable(false);
        button.setOnAction(event -> action.run());

        return button;
    }
}
