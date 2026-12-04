package ca.bcit.comp2522.termproject.mygame.ui;

import javafx.scene.control.Button;
import javafx.scene.control.Label;

import ca.bcit.comp2522.termproject.mygame.MyGame;
import ca.bcit.comp2522.termproject.mygame.engine.GameSession;
import ca.bcit.comp2522.termproject.mygame.progression.SaveData;

/**
 * The first screen of MyGame: start a run, spend Embers on unlocks, change
 * the settings, or go back to the terminal menu.
 *
 * @author Connor Whitesell
 * @version 1.0
 */
public class MainMenuScreen extends MenuScreen
{
    private static final double PANEL_WIDTH  = 460.0;
    private static final double PANEL_Y      = 150.0;
    private static final double BUTTON_WIDTH = 400.0;
    private static final String SUBTITLE     =
        "A boss-rush roguelite. Read the telegraphs, dodge, and build something absurd.";

    private final GameSession session;
    private final Label       records;

    /**
     * Builds the screen, hidden.
     *
     * @param session the session the screen belongs to
     * @throws IllegalArgumentException if session is null
     */
    public MainMenuScreen(final GameSession session)
    {
        super(PANEL_WIDTH, PANEL_Y);

        if(session == null)
        {
            throw new IllegalArgumentException("The session must not be null");
        }

        this.session = session;
        this.records = UiStyles.label("", UiStyles.SMALL);

        getPanel().getChildren().addAll(UiStyles.label(MyGame.TITLE, UiStyles.TITLE),
                                        UiStyles.label(SUBTITLE, UiStyles.TEXT),
                                        records,
                                        wideButton("Start Run", session::openPreparation),
                                        wideButton("Unlocks", session::openUnlocks),
                                        wideButton("Settings", session::openSettings),
                                        wideButton("Exit (back to the terminal menu)", session::quitGame));
    }

    @Override
    protected void refresh()
    {
        final SaveData save;

        save = session.getSave();

        records.setText(String.format("Embers: %d     Best run: %d bosses     Gauntlets completed: %d",
                                      save.getEmbers(), save.getBestBossesDefeated(),
                                      save.getGauntletsCompleted()));
    }

    private static Button wideButton(final String   text,
                                     final Runnable action)
    {
        final Button button;

        button = UiStyles.button(text, action);
        button.setPrefWidth(BUTTON_WIDTH);

        return button;
    }
}
