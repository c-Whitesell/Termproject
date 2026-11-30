/**
 * Tuning values for MyGame, kept in one place so they are easy to find and
 * change.
 *
 * All positions and sizes are in virtual pixels: the game always works on a
 * 1280 x 720 screen, and GameWindow scales that screen to fit the real window.
 * All times are in seconds.
 *
 * @author Connor Whitesell
 * @version 1.0
 */
public final class GameConfig
{
    /**
     * Width of the virtual screen.
     */
    public static final int VIRTUAL_WIDTH = 1280;

    /**
     * Height of the virtual screen.
     */
    public static final int VIRTUAL_HEIGHT = 720;

    /**
     * How many times per second the game state is updated, whatever the
     * frame rate is.
     */
    public static final int TICKS_PER_SECOND = 60;

    /**
     * Length of one update, in seconds.
     */
    public static final double TICK_SECONDS = 1.0 / TICKS_PER_SECOND;

    /**
     * The longest gap between two frames that is simulated. A longer gap
     * (e.g. while the window is being dragged) is cut to this, so the game
     * does not try to catch up on many seconds at once.
     */
    public static final double MAX_FRAME_SECONDS = 0.25;

    /**
     * Radius of the circular arena. Leaves room above and below it for the
     * boss bar and the ability hotbar.
     */
    public static final double ARENA_RADIUS = 300.0;

    /**
     * Horizontal centre of the arena.
     */
    public static final double ARENA_CENTER_X = VIRTUAL_WIDTH / 2.0;

    /**
     * Vertical centre of the arena.
     */
    public static final double ARENA_CENTER_Y = VIRTUAL_HEIGHT / 2.0;

    /**
     * Movement speed of the test marker, in virtual pixels per second.
     */
    public static final double MARKER_SPEED = 260.0;

    /**
     * Radius of the test marker's body.
     */
    public static final double MARKER_RADIUS = 12.0;

    /**
     * Smallest window width allowed.
     */
    public static final double MIN_WINDOW_WIDTH = 640.0;

    /**
     * Smallest window height allowed (keeps the 16:9 shape with the width).
     */
    public static final double MIN_WINDOW_HEIGHT = 360.0;

    /**
     * Share of the screen the window may take up when it first opens.
     */
    public static final double START_SCREEN_SHARE = 0.85;

    private GameConfig()
    {
    }
}
