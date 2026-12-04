package ca.bcit.comp2522.termproject.mygame.attacks;

import ca.bcit.comp2522.termproject.mygame.combat.Boss;
import ca.bcit.comp2522.termproject.mygame.combat.GameWorld;

/**
 * One step of a scripted boss phase: start some attacks, move somewhere, or
 * wait. A scripted phase runs its steps in order and then starts again from
 * the top, so the fight is the same every time and can be learned.
 *
 * @author Connor Whitesell
 * @version 1.0
 */
public abstract class ScriptStep
{
    /**
     * Starts the step.
     *
     * @param boss  the boss running the script
     * @param world the current encounter
     * @return the seconds to wait before the next step starts
     */
    public abstract double begin(final Boss      boss,
                                 final GameWorld world);
}
