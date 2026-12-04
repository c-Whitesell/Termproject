package ca.bcit.comp2522.termproject.mygame.engine;

import javafx.animation.AnimationTimer;

import ca.bcit.comp2522.termproject.mygame.graphics.Renderer;

/**
 * Drives the game: once per screen refresh it runs as many fixed-length
 * updates as real time calls for, then draws one frame.
 *
 * The order inside each frame is always the same:
 * 1. input  - JavaFX has already put this frame's key and mouse events into
 *             InputState
 * 2. update - the session (and its current fight) moves forward in fixed
 *             steps (see FixedTimestep)
 * 3. render - the world and the HUD are drawn once, as they are after the
 *             last update
 *
 * AnimationTimer runs on the JavaFX thread, so the session, the input and
 * the screens are all used from one thread.
 *
 * @author Connor Whitesell
 * @version 1.0
 */
public class GameLoop extends AnimationTimer
{
    private static final long NO_PREVIOUS_FRAME = -1L;

    private final GameSession        session;
    private final InputState         input;
    private final Renderer           renderer;
    private final DebugOverlay       debugOverlay;
    private final FixedTimestep      timestep;
    private final PerformanceCounter performance;
    private long                     previousFrameNanos;

    /**
     * Builds a loop. It does nothing until start() is called.
     *
     * @param session      the session to update
     * @param input        the input the session reads
     * @param renderer     draws the world
     * @param debugOverlay shows the frame rate and other developer information
     * @throws IllegalArgumentException if a value is null
     */
    public GameLoop(final GameSession  session,
                    final InputState   input,
                    final Renderer     renderer,
                    final DebugOverlay debugOverlay)
    {
        if(session == null || input == null || renderer == null || debugOverlay == null)
        {
            throw new IllegalArgumentException("The session, input, renderer and debug overlay must not be null");
        }

        this.session       = session;
        this.input         = input;
        this.renderer      = renderer;
        this.debugOverlay  = debugOverlay;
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
            session.update(GameConfig.TICK_SECONDS, input);
            input.endTick();
        }

        session.render(renderer);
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
