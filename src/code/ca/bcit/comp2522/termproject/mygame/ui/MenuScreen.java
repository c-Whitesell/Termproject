package ca.bcit.comp2522.termproject.mygame.ui;

import javafx.scene.layout.VBox;

import ca.bcit.comp2522.termproject.mygame.engine.GameConfig;

/**
 * The shared parts of every menu screen: a dark panel centred near the top
 * of the virtual screen, which starts hidden.
 *
 * Each screen calls show() to appear. show() first calls the screen's own
 * refresh(), so every screen fills in up-to-date information before it is
 * seen (the Template Method idea: the base class fixes the order of the
 * steps, subclasses fill in one of them).
 *
 * @author Connor Whitesell
 * @version 1.0
 */
public abstract class MenuScreen
{
    private static final double SPACING = 10.0;

    private final VBox panel;

    /**
     * Builds an empty, hidden panel.
     *
     * @param width the panel's width
     * @param y     the panel's distance from the top of the screen
     */
    protected MenuScreen(final double width,
                         final double y)
    {
        panel = new VBox(SPACING);
        panel.setStyle(UiStyles.PANEL);
        panel.setPrefWidth(width);
        panel.setMaxWidth(width);
        panel.relocate((GameConfig.VIRTUAL_WIDTH - width) / 2.0, y);
        panel.setVisible(false);
    }

    /**
     * Brings the screen's information up to date and shows it.
     */
    public void show()
    {
        refresh();
        panel.setVisible(true);
    }

    /**
     * Hides the screen.
     */
    public void hide()
    {
        panel.setVisible(false);
    }

    /**
     * @return true while the screen is shown
     */
    public boolean isShowing()
    {
        return panel.isVisible();
    }

    /**
     * @return the node to add to the HUD layer
     */
    public VBox getNode()
    {
        return panel;
    }

    /**
     * Fills in up-to-date information. Called every time the screen is shown.
     */
    protected abstract void refresh();

    /**
     * @return the panel, for subclasses to add their contents to
     */
    protected VBox getPanel()
    {
        return panel;
    }
}
