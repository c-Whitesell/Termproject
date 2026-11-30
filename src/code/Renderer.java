import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.shape.StrokeLineCap;

/**
 * Draws the world onto the canvas. It only reads the world and never changes it.
 *
 * All drawing is done in virtual 1280 x 720 coordinates. Before drawing, the
 * canvas is given a scale transform, so the same drawing code fills a small
 * window or a fullscreen monitor. Scaling the drawing (rather than stretching
 * a finished 1280 x 720 picture) keeps lines and future pixel art sharp.
 *
 * @author Connor Whitesell
 * @version 1.0
 */
public class Renderer
{
    private static final Color  BACKGROUND_COLOR  = Color.web("#0b0d12");
    private static final Color  FLOOR_COLOR       = Color.web("#1b2130");
    private static final Color  FLOOR_LINE_COLOR  = Color.web("#262e40");
    private static final Color  EDGE_COLOR        = Color.web("#7d8db0");
    private static final Color  EDGE_GLOW_COLOR   = Color.web("#7d8db0", 0.25);
    private static final Color  MARKER_COLOR      = Color.web("#4fc3f7");
    private static final Color  MARKER_EDGE_COLOR = Color.web("#0d47a1");
    private static final Color  AIM_COLOR         = Color.web("#4fc3f7", 0.5);
    private static final double EDGE_WIDTH        = 4.0;
    private static final double EDGE_GLOW_WIDTH   = 12.0;
    private static final double FLOOR_LINE_WIDTH  = 2.0;
    private static final double MARKER_EDGE_WIDTH = 3.0;
    private static final double AIM_WIDTH         = 2.0;
    private static final double AIM_DASH_LENGTH   = 8.0;
    private static final int    FLOOR_RINGS       = 3;

    private final Canvas          canvas;
    private final GraphicsContext graphics;
    private double                scale;

    /**
     * Builds a renderer for a canvas.
     *
     * @param canvas the canvas to draw on
     */
    public Renderer(final Canvas canvas)
    {
        this.canvas   = canvas;
        this.graphics = canvas.getGraphicsContext2D();
        this.scale    = 1.0;

        // keep pixel art crisp when images are scaled up
        graphics.setImageSmoothing(false);
    }

    /**
     * Sets how many real pixels one virtual pixel takes up.
     *
     * @param scale the new scale
     * @throws IllegalArgumentException if scale is not positive
     */
    public void setScale(final double scale)
    {
        if(scale <= 0.0)
        {
            throw new IllegalArgumentException("The scale must be positive");
        }

        this.scale = scale;
    }

    /**
     * @return how many real pixels one virtual pixel takes up
     */
    public double getScale()
    {
        return scale;
    }

    /**
     * Draws one frame.
     *
     * @param world the world to draw
     */
    public void render(final GameWorld world)
    {
        graphics.setTransform(scale, 0.0, 0.0, scale, 0.0, 0.0);

        graphics.setFill(BACKGROUND_COLOR);
        graphics.fillRect(0.0, 0.0, GameConfig.VIRTUAL_WIDTH, GameConfig.VIRTUAL_HEIGHT);

        drawArena(world.getArena());
        drawAimLine(world.getMarkerPosition(), world.getAimPoint());
        drawMarker(world.getMarkerPosition());
    }

    /**
     * @return the canvas being drawn on
     */
    public Canvas getCanvas()
    {
        return canvas;
    }

    private void drawArena(final CircularArena arena)
    {
        final Vector2 center;
        final double  radius;

        center = arena.getCenter();
        radius = arena.getRadius();

        graphics.setFill(FLOOR_COLOR);
        fillCircle(center, radius);

        drawFloorMarkings(center, radius);

        graphics.setStroke(EDGE_GLOW_COLOR);
        graphics.setLineWidth(EDGE_GLOW_WIDTH);
        strokeCircle(center, radius);

        graphics.setStroke(EDGE_COLOR);
        graphics.setLineWidth(EDGE_WIDTH);
        strokeCircle(center, radius);
    }

    // faint rings and a cross help the player judge distances from the centre
    private void drawFloorMarkings(final Vector2 center,
                                   final double  radius)
    {
        graphics.setStroke(FLOOR_LINE_COLOR);
        graphics.setLineWidth(FLOOR_LINE_WIDTH);

        for(int ring = 1; ring < FLOOR_RINGS; ring++)
        {
            strokeCircle(center, radius * ring / FLOOR_RINGS);
        }

        graphics.strokeLine(center.getX() - radius, center.getY(),
                            center.getX() + radius, center.getY());
        graphics.strokeLine(center.getX(), center.getY() - radius,
                            center.getX(), center.getY() + radius);
    }

    private void drawAimLine(final Vector2 from,
                             final Vector2 to)
    {
        graphics.setStroke(AIM_COLOR);
        graphics.setLineWidth(AIM_WIDTH);
        graphics.setLineCap(StrokeLineCap.ROUND);
        graphics.setLineDashes(AIM_DASH_LENGTH);
        graphics.strokeLine(from.getX(), from.getY(), to.getX(), to.getY());
        graphics.setLineDashes(null);
    }

    private void drawMarker(final Vector2 position)
    {
        graphics.setFill(MARKER_COLOR);
        fillCircle(position, GameConfig.MARKER_RADIUS);

        graphics.setStroke(MARKER_EDGE_COLOR);
        graphics.setLineWidth(MARKER_EDGE_WIDTH);
        strokeCircle(position, GameConfig.MARKER_RADIUS);
    }

    private void fillCircle(final Vector2 center,
                            final double  radius)
    {
        graphics.fillOval(center.getX() - radius, center.getY() - radius,
                          radius * 2.0, radius * 2.0);
    }

    private void strokeCircle(final Vector2 center,
                              final double  radius)
    {
        graphics.strokeOval(center.getX() - radius, center.getY() - radius,
                            radius * 2.0, radius * 2.0);
    }
}
