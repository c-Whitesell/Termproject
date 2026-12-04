package ca.bcit.comp2522.termproject.mygame.attacks;

import ca.bcit.comp2522.termproject.mygame.combat.Boss;
import ca.bcit.comp2522.termproject.mygame.combat.GameWorld;

/**
 * A script step that does nothing for a while, giving the player a moment
 * between mechanics.
 *
 * @author Connor Whitesell
 * @version 1.0
 */
public class WaitStep extends ScriptStep
{
    private final double seconds;

    /**
     * Builds the step.
     *
     * @param seconds how long to wait
     * @throws IllegalArgumentException if seconds is negative
     */
    public WaitStep(final double seconds)
    {
        if(seconds < 0.0)
        {
            throw new IllegalArgumentException("A wait must not be negative");
        }

        this.seconds = seconds;
    }

    @Override
    public double begin(final Boss      boss,
                        final GameWorld world)
    {
        return seconds;
    }
}
