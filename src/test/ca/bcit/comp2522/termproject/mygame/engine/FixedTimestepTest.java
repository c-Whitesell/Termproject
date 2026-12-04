package ca.bcit.comp2522.termproject.mygame.engine;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Checks that FixedTimestep gives the same number of updates per second
 * whatever the frame rate is.
 *
 * @author Connor Whitesell
 * @version 1.0
 */
class FixedTimestepTest
{
    private static final int    TICKS_PER_SECOND  = 60;
    private static final double MAX_FRAME_SECONDS = 0.25;
    private static final long   NANOS_PER_SECOND  = 1_000_000_000L;

    private FixedTimestep timestep;

    @BeforeEach
    void setUp()
    {
        timestep = new FixedTimestep(TICKS_PER_SECOND, MAX_FRAME_SECONDS);
    }

    @Test
    void sixtyUpdatesPerSecondAtSixtyFramesPerSecond()
    {
        assertEquals(60, runFrames(60, NANOS_PER_SECOND / 60));
    }

    @Test
    void sixtyUpdatesPerSecondAtOneHundredFortyFourFramesPerSecond()
    {
        assertEquals(60, runFrames(144, NANOS_PER_SECOND / 144));
    }

    @Test
    void sixtyUpdatesPerSecondAtThirtyFramesPerSecond()
    {
        assertEquals(60, runFrames(30, NANOS_PER_SECOND / 30));
    }

    @Test
    void shortFrameRunsNoUpdateButKeepsTheTime()
    {
        final long halfStep;

        halfStep = NANOS_PER_SECOND / 120;

        assertEquals(0, timestep.advance(halfStep));
        assertEquals(1, timestep.advance(halfStep + 1));
    }

    @Test
    void longPauseIsCappedAtTheMaximumFrameTime()
    {
        /* a 5 second freeze only simulates 0.25 s = 15 updates */
        assertEquals(15, timestep.advance(5 * NANOS_PER_SECOND));
    }

    @Test
    void resetThrowsAwayStoredTime()
    {
        timestep.advance(NANOS_PER_SECOND / 120);
        timestep.reset();

        assertEquals(0, timestep.advance(NANOS_PER_SECOND / 120));
    }

    @Test
    void negativeTimeIsRejected()
    {
        assertThrows(IllegalArgumentException.class, () -> timestep.advance(-1L));
    }

    @Test
    void invalidStepIsRejected()
    {
        assertThrows(IllegalArgumentException.class, () -> new FixedTimestep(0, MAX_FRAME_SECONDS));
        assertThrows(IllegalArgumentException.class, () -> new FixedTimestep(1, 0.5));
    }

    /* runs one second's worth of evenly spaced frames and counts the updates */
    private int runFrames(final int  frames,
                          final long frameNanos)
    {
        long total;
        long remainder;

        total     = 0;
        remainder = NANOS_PER_SECOND - frames * frameNanos;

        for(int i = 0; i < frames; i++)
        {
            total += timestep.advance(frameNanos);
        }

        /* integer division may leave a few nanoseconds of the second unused */
        total += timestep.advance(remainder);

        return (int) total;
    }
}
