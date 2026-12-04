package ca.bcit.comp2522.termproject.mygame.progression;

/**
 * Which cooldown rules an ability follows.
 *
 * @author Connor Whitesell
 * @version 1.0
 */
public enum AbilityType
{
    /**
     * Uses the shared global cooldown (GCD): after any GCD ability, all GCD
     * abilities wait for the GCD to finish.
     */
    GCD,

    /**
     * Off the global cooldown (oGCD): has its own cooldown and can be used
     * between GCD abilities.
     */
    OGCD
}
