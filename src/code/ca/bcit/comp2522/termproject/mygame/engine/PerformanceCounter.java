package ca.bcit.comp2522.termproject.mygame.engine;

/**
 * Counts frames drawn and game updates run, and reports both once per second.
 * Used by the debug overlay to check that the game updates 60 times a second
 * whatever the frame rate is.
 *
 * @author Connor Whitesell
 * @version 1.0
 */
public class PerformanceCounter
{
    private static final long NANOS_PER_SECOND = 1_000_000_000L;
    private static final long NOT_STARTED      = -1L;

    private long periodStartNanos;
    private int  framesThisPeriod;
    private int  ticksThisPeriod;
    private int  framesPerSecond;
    private int  ticksPerSecond;

    /**
     * Starts with no measurements.
     */
    public PerformanceCounter()
    {
        periodStartNanos = NOT_STARTED;
        framesThisPeriod = 0;
        ticksThisPeriod  = 0;
        framesPerSecond  = 0;
        ticksPerSecond   = 0;
    }

    /**
     * Records one drawn frame.
     *
     * @param nowNanos the time of the frame, in nanoseconds
     * @param ticksRun the number of game updates run before the frame
     */
    public void recordFrame(final long nowNanos,
                            final int  ticksRun)
    {
        if(periodStartNanos == NOT_STARTED)
        {
            periodStartNanos = nowNanos;
        }

        framesThisPeriod++;
        ticksThisPeriod += ticksRun;

        if(nowNanos - periodStartNanos >= NANOS_PER_SECOND)
        {
            framesPerSecond  = framesThisPeriod;
            ticksPerSecond   = ticksThisPeriod;
            framesThisPeriod = 0;
            ticksThisPeriod  = 0;
            periodStartNanos = nowNanos;
        }
    }

    /**
     * @return the frames drawn during the last full second
     */
    public int getFramesPerSecond()
    {
        return framesPerSecond;
    }

    /**
     * @return the game updates run during the last full second
     */
    public int getTicksPerSecond()
    {
        return ticksPerSecond;
    }
}
