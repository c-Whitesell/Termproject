package ca.bcit.comp2522.termproject.mygame.engine;

/**
 * Turns uneven real time between frames into a whole number of equal-length
 * game updates.
 *
 * Screens refresh at different rates (60, 144 Hz...) and frames are never
 * perfectly even. If the game moved things by "one step per frame", it would
 * run faster on faster screens. Instead, real time is added to an
 * accumulator, and the game is updated once for every full step stored in
 * it. Leftover time carries over to the next frame, so over a second the game
 * always gets exactly the same number of updates.
 *
 * One step is 1/60 of a second, which is not a whole number of nanoseconds.
 * To avoid rounding, time is stored multiplied by the number of steps per
 * second: a step is then exactly one second's worth of nanoseconds.
 *
 * @author Connor Whitesell
 * @version 1.0
 */
public class FixedTimestep
{
    private static final long NANOS_PER_SECOND = 1_000_000_000L;

    private final int  ticksPerSecond;
    private final long maxFrameNanos;
    private long       accumulated;

    /**
     * Builds a timestep.
     *
     * @param ticksPerSecond  the number of updates per second
     * @param maxFrameSeconds the longest frame gap that is simulated; longer
     *                        gaps are cut to this
     * @throws IllegalArgumentException if a value is not positive, or the
     *                                  maximum is shorter than one update
     */
    public FixedTimestep(final int    ticksPerSecond,
                         final double maxFrameSeconds)
    {
        if(ticksPerSecond <= 0 || maxFrameSeconds * ticksPerSecond < 1.0)
        {
            throw new IllegalArgumentException("Updates per second must be positive and one " +
                                               "update must fit in the maximum frame time");
        }

        this.ticksPerSecond = ticksPerSecond;
        this.maxFrameNanos  = Math.round(maxFrameSeconds * NANOS_PER_SECOND);
        this.accumulated    = 0L;
    }

    /**
     * Adds the real time since the last frame and works out how many updates
     * to run now.
     *
     * @param elapsedNanos the time since the last frame, in nanoseconds
     * @return the number of updates to run (may be 0)
     * @throws IllegalArgumentException if elapsedNanos is negative
     */
    public int advance(final long elapsedNanos)
    {
        int steps;

        if(elapsedNanos < 0L)
        {
            throw new IllegalArgumentException("Elapsed time must not be negative");
        }

        accumulated += Math.min(elapsedNanos, maxFrameNanos) * ticksPerSecond;
        steps        = 0;

        while(accumulated >= NANOS_PER_SECOND)
        {
            accumulated -= NANOS_PER_SECOND;
            steps++;
        }

        return steps;
    }

    /**
     * Throws away any stored time, e.g. when the game is restarted.
     */
    public void reset()
    {
        accumulated = 0L;
    }
}
