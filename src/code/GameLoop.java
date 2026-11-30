import javafx.animation.AnimationTimer;

/**
 * Drives the game: once per screen refresh it runs as many fixed-length
 * updates as real time calls for, then draws one frame.
 *
 * The order inside each frame is always the same:
 * 1. input  - JavaFX has already put this frame's key and mouse events into
 *             InputState
 * 2. update - the world moves forward in fixed steps (see FixedTimestep)
 * 3. render - the world and the HUD are drawn once, as they are after the
 *             last update
 *
 * AnimationTimer runs on the JavaFX thread, so the world, the input and the
 * HUD are all used from one thread.
 *
 * @author Connor Whitesell
 * @version 1.0
 */
public class GameLoop extends AnimationTimer
{
    private static final long NO_PREVIOUS_FRAME = -1L;

    private final GameWorld          world;
    private final InputState         input;
    private final Renderer           renderer;
    private final DebugOverlay       debugOverlay;
    private final CombatHud          hud;
    private final FixedTimestep      timestep;
    private final PerformanceCounter performance;
    private long                     previousFrameNanos;

    /**
     * Builds a loop. It does nothing until start() is called.
     *
     * @param world        the world to update
     * @param input        the input the world reads
     * @param renderer     draws the world
     * @param debugOverlay shows the frame rate and other developer information
     * @param hud          shows health, cooldowns and the fight's result
     */
    public GameLoop(final GameWorld    world,
                    final InputState   input,
                    final Renderer     renderer,
                    final DebugOverlay debugOverlay,
                    final CombatHud    hud)
    {
        this.world         = world;
        this.input         = input;
        this.renderer      = renderer;
        this.debugOverlay  = debugOverlay;
        this.hud           = hud;
        this.timestep      = new FixedTimestep(GameConfig.TICKS_PER_SECOND, GameConfig.MAX_FRAME_SECONDS);
        this.performance   = new PerformanceCounter();
        previousFrameNanos = NO_PREVIOUS_FRAME;
    }

    /**
     * Runs one frame. Called by JavaFX about once per screen refresh.
     *
     * @param nowNanos the time of this frame, in nanoseconds
     */
    @Override
    public void handle(final long nowNanos)
    {
        final int ticks;

        if(previousFrameNanos == NO_PREVIOUS_FRAME)
        {
            ticks = 0;
        }
        else
        {
            ticks = timestep.advance(nowNanos - previousFrameNanos);
        }

        previousFrameNanos = nowNanos;

        for(int i = 0; i < ticks; i++)
        {
            world.update(GameConfig.TICK_SECONDS, input);
            input.endTick();
        }

        renderer.render(world);
        hud.update(world);
        performance.recordFrame(nowNanos, ticks);
        debugOverlay.update(performance, renderer.getScale(), input.getMousePosition());
    }

    /**
     * Stops the loop. If it is started again, it carries on from "now"
     * instead of trying to catch up on the time it was stopped.
     */
    @Override
    public void stop()
    {
        super.stop();
        previousFrameNanos = NO_PREVIOUS_FRAME;
        timestep.reset();
    }
}
