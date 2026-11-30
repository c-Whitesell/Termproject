import javafx.scene.input.KeyCode;

/**
 * The keys MyGame listens to. They are kept together so that they can later
 * be made customizable in one place.
 *
 * @author Connor Whitesell
 * @version 1.0
 */
public final class Controls
{
    /**
     * Move up.
     */
    public static final KeyCode MOVE_UP = KeyCode.W;

    /**
     * Move left.
     */
    public static final KeyCode MOVE_LEFT = KeyCode.A;

    /**
     * Move down.
     */
    public static final KeyCode MOVE_DOWN = KeyCode.S;

    /**
     * Move right.
     */
    public static final KeyCode MOVE_RIGHT = KeyCode.D;

    /**
     * Leave the game. (Later this will open the pause menu.)
     */
    public static final KeyCode BACK = KeyCode.ESCAPE;

    /**
     * Switch between a window and fullscreen.
     */
    public static final KeyCode TOGGLE_FULLSCREEN = KeyCode.F11;

    /**
     * Show or hide the developer information (frame rate, scale...).
     */
    public static final KeyCode TOGGLE_DEBUG = KeyCode.F3;

    private Controls()
    {
    }
}
