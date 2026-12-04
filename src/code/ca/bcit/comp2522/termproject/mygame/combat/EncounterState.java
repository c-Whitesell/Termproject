package ca.bcit.comp2522.termproject.mygame.combat;

/**
 * Whether a boss fight is still going, and if not, who won.
 *
 * @author Connor Whitesell
 * @version 1.0
 */
public enum EncounterState
{
    /**
     * The fight is still going.
     */
    IN_PROGRESS,

    /**
     * The player ran out of health.
     */
    PLAYER_DEFEATED,

    /**
     * The boss ran out of health.
     */
    BOSS_DEFEATED
}
