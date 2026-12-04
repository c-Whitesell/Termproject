package ca.bcit.comp2522.termproject.mygame.combat;

/**
 * A timer that counts down to "ready". Used for the global cooldown, for
 * each oGCD ability and for the dodge.
 *
 * @author Connor Whitesell
 * @version 1.0
 */
public class Cooldown
{
    /*
     * adding up 1/60 s steps is not exact in floating point, so a cooldown
     * within a billionth of a second of zero counts as ready
     */
    private static final double TOLERANCE = 1e-9;

    private final double duration;
    private double       remaining;

    /**
     * Builds a cooldown that starts ready.
     *
     * @param duration how long the cooldown lasts once started, in seconds
     * @throws IllegalArgumentException if duration is negative
     */
    public Cooldown(final double duration)
    {
        if(duration < 0.0)
        {
            throw new IllegalArgumentException("A cooldown must not be negative");
        }

        this.duration  = duration;
        this.remaining = 0.0;
    }

    /**
     * Starts the cooldown at its normal duration.
     */
    public void start()
    {
        start(duration);
    }

    /**
     * Starts the cooldown at a different duration, e.g. when an upgrade
     * shortens it.
     *
     * @param seconds how long until the cooldown is ready
     * @throws IllegalArgumentException if seconds is negative
     */
    public void start(final double seconds)
    {
        if(seconds < 0.0)
        {
            throw new IllegalArgumentException("A cooldown must not be negative");
        }

        remaining = seconds;
    }

    /**
     * Counts the cooldown down.
     *
     * @param seconds the time that has passed
     */
    public void update(final double seconds)
    {
        remaining = Math.max(0.0, remaining - seconds);
    }

    /**
     * @return true when the cooldown has finished
     */
    public boolean isReady()
    {
        return remaining <= TOLERANCE;
    }

    /**
     * @return the seconds left until ready
     */
    public double getRemaining()
    {
        return remaining;
    }

    /**
     * @return the normal length of the cooldown
     */
    public double getDuration()
    {
        return duration;
    }

    /**
     * @return the share of the cooldown still to go, from 1.0 (just started)
     *         to 0.0 (ready); used to draw cooldown sweeps
     */
    public double getFractionRemaining()
    {
        if(duration <= 0.0)
        {
            return 0.0;
        }

        return Math.min(1.0, remaining / duration);
    }
}
