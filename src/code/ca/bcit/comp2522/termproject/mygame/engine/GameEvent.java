package ca.bcit.comp2522.termproject.mygame.engine;

/**
 * Something noteworthy that happened during an update, such as a dodge or
 * a boss being defeated. The world records these; other parts of the game
 * (sound effects, screen shake) react to them, so the game rules never have
 * to know about audio or visuals.
 *
 * Abilities record a "used" event of their own kind (zap, slash, beam...),
 * so each ability can sound different.
 *
 * @author Connor Whitesell
 * @version 1.0
 */
public enum GameEvent
{
    /**
     * An ability with no particular sound of its own was used.
     */
    ABILITY_USED,

    /**
     * A small magic projectile was fired (Arcane Bolt).
     */
    ABILITY_ZAP,

    /**
     * A close-range swing (Cleave).
     */
    ABILITY_SLASH,

    /**
     * A long piercing beam (Piercing Lance).
     */
    ABILITY_BEAM,

    /**
     * Several projectiles fired at once (Burst Shot).
     */
    ABILITY_VOLLEY,

    /**
     * A shield was raised (Barrier).
     */
    ABILITY_SHIELD,

    /**
     * A wave of fire (Flame Wave).
     */
    ABILITY_FIRE,

    /**
     * The player healed (Second Wind).
     */
    ABILITY_HEAL,

    /**
     * A blast around the player (Shatter).
     */
    ABILITY_SHATTER,

    /**
     * A teleport (Phase Step).
     */
    ABILITY_BLINK,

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
