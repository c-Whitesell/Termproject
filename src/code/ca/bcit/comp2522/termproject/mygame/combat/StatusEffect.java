package ca.bcit.comp2522.termproject.mygame.combat;

/**
 * One status effect on a combatant, such as a burn or a slow, with its own
 * strength and duration.
 *
 * A burn deals its damage in one-second ticks, so each tick shows up as a
 * readable damage number.
 *
 * @author Connor Whitesell
 * @version 1.0
 */
public class StatusEffect
{
    private static final double BURN_TICK_SECONDS = 1.0;

    private final StatusType type;
    private final double     strength;
    private final double     durationSeconds;
    private double           secondsLeft;
    private double           secondsSinceTick;

    /**
     * Builds a status effect at the start of its duration.
     *
     * @param type            the kind of effect
     * @param strength        how strong it is (see StatusType)
     * @param durationSeconds how long it lasts
     * @throws IllegalArgumentException if type is null or a number is not positive
     */
    public StatusEffect(final StatusType type,
                        final double     strength,
                        final double     durationSeconds)
    {
        if(type == null)
        {
            throw new IllegalArgumentException("The status type must not be null");
        }

        if(strength <= 0.0 || durationSeconds <= 0.0)
        {
            throw new IllegalArgumentException("Status strength and duration must be positive");
        }

        this.type             = type;
        this.strength         = strength;
        this.durationSeconds  = durationSeconds;
        this.secondsLeft      = durationSeconds;
        this.secondsSinceTick = 0.0;
    }

    /**
     * @return a new effect of the same kind, strength and duration, starting
     *         from the beginning; used when an attack applies its effect
     */
    public StatusEffect freshCopy()
    {
        return new StatusEffect(type, strength, durationSeconds);
    }

    /**
     * Ages the effect.
     *
     * @param seconds the time that has passed
     * @return the damage this effect deals during this time (only burns deal damage)
     */
    public double update(final double seconds)
    {
        double damage;

        damage            = 0.0;
        secondsLeft      -= seconds;
        secondsSinceTick += seconds;

        while(type == StatusType.BURN && secondsSinceTick >= BURN_TICK_SECONDS)
        {
            secondsSinceTick -= BURN_TICK_SECONDS;
            damage           += strength * BURN_TICK_SECONDS;
        }

        return damage;
    }

    /**
     * @return true once the effect has run out
     */
    public boolean isExpired()
    {
        /* the tolerance stops 1/60 s steps from leaving a sliver of time */
        return secondsLeft <= 1e-9;
    }

    /**
     * @return the kind of effect
     */
    public StatusType getType()
    {
        return type;
    }

    /**
     * @return how strong the effect is
     */
    public double getStrength()
    {
        return strength;
    }

    /**
     * @return the full duration of the effect
     */
    public double getDurationSeconds()
    {
        return durationSeconds;
    }

    /**
     * @return the seconds left before the effect runs out
     */
    public double getSecondsLeft()
    {
        return Math.max(0.0, secondsLeft);
    }
}
