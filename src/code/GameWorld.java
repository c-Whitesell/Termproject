import javafx.scene.input.KeyCode;

/**
 * Everything that exists in the current encounter, and the rules that move
 * it forward one update at a time.
 *
 * The world never draws anything and never talks to JavaFX nodes: it only
 * reads the input and changes its own state. Renderer draws it afterwards.
 *
 * For Phase 1 the world only holds the arena and a test marker that moves
 * with WASD, to prove that input, the update loop and arena collision work.
 * Phase 2 replaces the marker with the real Player.
 *
 * @author Connor Whitesell
 * @version 1.0
 */
public class GameWorld
{
    // a CircularArena rather than any Arena, because Renderer needs its radius
    // to draw it; other shapes would each need their own drawing code
    private final CircularArena arena;
    private Vector2             markerPosition;
    private Vector2             aimPoint;

    /**
     * Builds the world with the marker in the middle of the arena.
     */
    public GameWorld()
    {
        arena          = new CircularArena(new Vector2(GameConfig.ARENA_CENTER_X,
                                                       GameConfig.ARENA_CENTER_Y),
                                           GameConfig.ARENA_RADIUS);
        markerPosition = arena.getCenter();
        aimPoint       = arena.getCenter();
    }

    /**
     * Moves the world forward by one update.
     *
     * @param seconds the length of the update
     * @param input   what the player is pressing
     */
    public void update(final double     seconds,
                       final InputState input)
    {
        final Vector2 direction;
        final Vector2 moved;

        direction      = readMoveDirection(input);
        moved          = markerPosition.add(direction.multiply(GameConfig.MARKER_SPEED * seconds));
        markerPosition = arena.keepInside(moved, GameConfig.MARKER_RADIUS);
        aimPoint       = input.getMousePosition();
    }

    /**
     * @return the arena
     */
    public CircularArena getArena()
    {
        return arena;
    }

    /**
     * @return the centre of the test marker
     */
    public Vector2 getMarkerPosition()
    {
        return markerPosition;
    }

    /**
     * @return the point the marker is aiming at (the mouse)
     */
    public Vector2 getAimPoint()
    {
        return aimPoint;
    }

    /*
     * Turns the held movement keys into a direction of length 1 (or zero).
     * Normalizing stops diagonal movement from being faster than straight
     * movement.
     */
    private static Vector2 readMoveDirection(final InputState input)
    {
        final double dx;
        final double dy;

        dx = axis(input, Controls.MOVE_RIGHT, Controls.MOVE_LEFT);
        dy = axis(input, Controls.MOVE_DOWN, Controls.MOVE_UP);

        return new Vector2(dx, dy).normalize();
    }

    // +1 if only the positive key is held, -1 if only the negative one, else 0
    private static double axis(final InputState input,
                               final KeyCode    positive,
                               final KeyCode    negative)
    {
        double value;

        value = 0.0;

        if(input.isHeld(positive))
        {
            value++;
        }

        if(input.isHeld(negative))
        {
            value--;
        }

        return value;
    }
}
