import javafx.stage.Stage;

/**
 * A top-down boss-rush game: the player fights a series of bosses in a
 * circular arena, dodging telegraphed attacks and growing stronger between
 * fights.
 *
 * This class is the game's entry point from the main menu. It opens the game
 * window and returns when the window is closed.
 *
 * @author Connor Whitesell
 * @version 1.0
 */
public class MyGame implements Playable
{
    /**
     * The name of the game, shown in the menu and the window title.
     */
    public static final String TITLE = "Gauntlet of Embers";

    @Override
    public void play()
    {
        FxToolkit.showAndWait(this::buildWindow);
    }

    /* runs on the JavaFX thread */
    private Stage buildWindow()
    {
        final GameWindow window;

        window = new GameWindow(TITLE);

        return window.getStage();
    }
}
