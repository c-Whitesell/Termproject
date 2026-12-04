package ca.bcit.comp2522.termproject.mygame.attacks;

/**
 * How a boss attack chooses where to land. Every attack states one of these,
 * so its behaviour is clear from its definition.
 *
 * @author Connor Whitesell
 * @version 1.0
 */
public enum Targeting
{
    /**
     * Aimed at where the player was when the telegraph appeared. Moving away
     * after that is enough to dodge.
     */
    SNAPSHOT_PLAYER,

    /**
     * Follows the player during the wind-up, then locks in place shortly
     * before landing. The player has to move after it locks.
     */
    TRACK_PLAYER,

    /**
     * Ignores the player: the zones depend only on the arena (and possibly
     * randomness).
     */
    FIXED
}
