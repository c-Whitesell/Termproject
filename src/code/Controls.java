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
     * Dodge in the direction of movement (or of the mouse when standing still).
     */
    public static final KeyCode DODGE = KeyCode.SPACE;

    /**
     * Restart the encounter once it is over.
     */
    public static final KeyCode RESTART = KeyCode.ENTER;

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

    private static final KeyCode[] ABILITY_KEYS =
    {
        KeyCode.DIGIT1, KeyCode.DIGIT2, KeyCode.DIGIT3,
        KeyCode.DIGIT4, KeyCode.DIGIT5, KeyCode.DIGIT6
    };

    private Controls()
    {
    }

    /**
     * @param slot the ability slot, from 0 to 5
     * @return the key that uses the ability in that slot
     * @throws IllegalArgumentException if slot is out of range
     */
    public static KeyCode getAbilityKey(final int slot)
    {
        if(slot < 0 || slot >= ABILITY_KEYS.length)
        {
            throw new IllegalArgumentException("Slot must be from 0 to " + (ABILITY_KEYS.length - 1));
        }

        return ABILITY_KEYS[slot];
    }
}
