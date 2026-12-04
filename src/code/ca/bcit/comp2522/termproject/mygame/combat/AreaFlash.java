package ca.bcit.comp2522.termproject.mygame.combat;

import java.util.Collections;
import java.util.List;

import ca.bcit.comp2522.termproject.mygame.attacks.AttackShape;

/**
 * A short flash showing zones that have just been hit: a boss attack landing
 * or a player ability striking. It is only for show and fades out quickly.
 *
 * @author Connor Whitesell
 * @version 1.0
 */
public class AreaFlash
{
    private static final double DURATION_SECONDS = 0.4;

    private final List<AttackShape> shapes;
    private final boolean           friendly;
    private double                  secondsLeft;

    /**
     * Builds a flash.
     *
     * @param shapes   the zones that were hit
     * @param friendly true for the player's abilities, false for boss attacks
     * @throws IllegalArgumentException if shapes is null
     */
    public AreaFlash(final List<AttackShape> shapes,
                     final boolean           friendly)
    {
        if(shapes == null)
        {
            throw new IllegalArgumentException("The shapes must not be null");
        }

        this.shapes      = shapes;
        this.friendly    = friendly;
        this.secondsLeft = DURATION_SECONDS;
    }

    /**
     * @param seconds the time that has passed
     */
    public void update(final double seconds)
    {
        secondsLeft -= seconds;
    }

    /**
     * @return true once the flash has faded out
     */
    public boolean isExpired()
    {
        return secondsLeft <= 0.0;
    }

    /**
     * @return how visible the flash is, from 1.0 (new) to 0.0 (gone)
     */
    public double getStrength()
    {
        return Math.max(0.0, secondsLeft / DURATION_SECONDS);
    }

    /**
     * @return true for the player's abilities, false for boss attacks
     */
    public boolean isFriendly()
    {
        return friendly;
    }

    /**
     * @return the zones that were hit
     */
    public List<AttackShape> getShapes()
    {
        return Collections.unmodifiableList(shapes);
    }
}
