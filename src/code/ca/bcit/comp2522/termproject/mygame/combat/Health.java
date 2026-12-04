package ca.bcit.comp2522.termproject.mygame.combat;

/**
 * Hit points that can be lost and restored, never going below 0 or above the
 * maximum. Used by both the player and the bosses.
 *
 * @author Connor Whitesell
 * @version 1.0
 */
public class Health
{
    private final double maximum;
    private double       current;

    /**
     * Builds full health.
     *
     * @param maximum the most hit points possible
     * @throws IllegalArgumentException if maximum is not positive
     */
    public Health(final double maximum)
    {
        if(maximum <= 0.0)
        {
            throw new IllegalArgumentException("Maximum health must be positive");
        }

        this.maximum = maximum;
        this.current = maximum;
    }

    /**
     * Removes hit points.
     *
     * @param amount the damage to take
     * @return the hit points actually lost (less than amount if health ran out)
     * @throws IllegalArgumentException if amount is negative
     */
    public double damage(final double amount)
    {
        final double lost;

        validateAmount(amount);

        lost     = Math.min(amount, current);
        current -= lost;

        return lost;
    }

    /**
     * Restores hit points.
     *
     * @param amount the healing to receive
     * @return the hit points actually restored (less than amount if health
     *         reached the maximum)
     * @throws IllegalArgumentException if amount is negative
     */
    public double heal(final double amount)
    {
        final double restored;

        validateAmount(amount);

        restored = Math.min(amount, maximum - current);
        current += restored;

        return restored;
    }

    /**
     * @return the current hit points
     */
    public double getCurrent()
    {
        return current;
    }

    /**
     * @return the most hit points possible
     */
    public double getMaximum()
    {
        return maximum;
    }

    /**
     * @return current divided by maximum, from 0.0 to 1.0
     */
    public double getFraction()
    {
        return current / maximum;
    }

    /**
     * @return true if no hit points are left
     */
    public boolean isDepleted()
    {
        return current <= 0.0;
    }

    private static void validateAmount(final double amount)
    {
        if(amount < 0.0)
        {
            throw new IllegalArgumentException("The amount must not be negative");
        }
    }
}
