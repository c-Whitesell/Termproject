package ca.bcit.comp2522.termproject.mygame.ui;

import javafx.scene.control.Button;

import ca.bcit.comp2522.termproject.mygame.engine.GameSession;

/**
 * Shown when Esc is pressed during a fight. The fight stays frozen until the
 * player resumes.
 *
 * @author Connor Whitesell
 * @version 1.0
 */
public class PauseScreen extends MenuScreen
{
    private static final double PANEL_WIDTH  = 380.0;
    private static final double PANEL_Y      = 200.0;
    private static final double BUTTON_WIDTH = 320.0;

    /**
     * Builds the screen, hidden.
     *
     * @param session the session the screen belongs to
     * @throws IllegalArgumentException if session is null
     */
    public PauseScreen(final GameSession session)
    {
        super(PANEL_WIDTH, PANEL_Y);

        if(session == null)
        {
            throw new IllegalArgumentException("The session must not be null");
        }

        getPanel().getChildren().addAll(UiStyles.label("Paused", UiStyles.TITLE),
                                        wideButton("Resume (Esc)", session::resume),
                                        wideButton("Settings", session::openSettings),
                                        wideButton("Abandon the run", session::abandonRun));
    }

    @Override
    protected void refresh()
    {
        /* nothing on this screen changes */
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
