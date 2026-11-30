/**
 * Something noteworthy that happened during an update, such as a dodge or
 * a boss being defeated. The world records these; other parts of the game
 * (such as sound effects) react to them, so the game rules never have to
 * know about audio.
 *
 * @author Connor Whitesell
 * @version 1.0
 */
public enum GameEvent
{
    /**
     * The player used an ability.
     */
    ABILITY_USED,

    /**
     * The player dodged.
     */
    DODGE,

    /**
     * The boss started an attack.
     */
    BOSS_ATTACK,

    /**
     * The player's attack hit the boss.
     */
    BOSS_HIT,

    /**
     * A boss attack hit the player.
     */
    PLAYER_HIT,

    /**
     * The boss ran out of health.
     */
    BOSS_DEFEATED,

    /**
     * The player ran out of health.
     */
    PLAYER_DEFEATED
}
