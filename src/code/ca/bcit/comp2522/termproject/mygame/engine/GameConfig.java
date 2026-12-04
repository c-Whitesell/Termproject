package ca.bcit.comp2522.termproject.mygame.engine;

import java.util.List;

/**
 * Tuning values for MyGame, kept in one place so they are easy to find and
 * change.
 *
 * All positions and sizes are in virtual pixels: the game always works on a
 * 1280 x 720 screen, and GameWindow scales that screen to fit the real window.
 * All times are in seconds.
 *
 * @author Connor Whitesell
 * @version 1.0
 */
public final class GameConfig
{
    /**
     * Width of the virtual screen.
     */
    public static final int VIRTUAL_WIDTH = 1280;

    /**
     * Height of the virtual screen.
     */
    public static final int VIRTUAL_HEIGHT = 720;

    /**
     * How many times per second the game state is updated, whatever the
     * frame rate is.
     */
    public static final int TICKS_PER_SECOND = 60;

    /**
     * Length of one update, in seconds.
     */
    public static final double TICK_SECONDS = 1.0 / TICKS_PER_SECOND;

    /**
     * The longest gap between two frames that is simulated. A longer gap
     * (e.g. while the window is being dragged) is cut to this, so the game
     * does not try to catch up on many seconds at once.
     */
    public static final double MAX_FRAME_SECONDS = 0.25;

    /**
     * Radius of the circular arena. Leaves room above and below it for the
     * boss bar and the ability hotbar.
     */
    public static final double ARENA_RADIUS = 300.0;

    /**
     * Horizontal centre of the arena.
     */
    public static final double ARENA_CENTER_X = VIRTUAL_WIDTH / 2.0;

    /**
     * Vertical centre of the arena.
     */
    public static final double ARENA_CENTER_Y = VIRTUAL_HEIGHT / 2.0;

    /**
     * Player walking speed, in virtual pixels per second.
     */
    public static final double PLAYER_SPEED = 240.0;

    /**
     * Radius of the player's hitbox.
     */
    public static final double PLAYER_RADIUS = 12.0;

    /**
     * The player's starting maximum health.
     */
    public static final double PLAYER_MAX_HEALTH = 100.0;

    /**
     * How far below the arena centre the player starts.
     */
    public static final double PLAYER_START_OFFSET = 200.0;

    /**
     * Speed of the dodge dash, in virtual pixels per second.
     */
    public static final double DODGE_SPEED = 760.0;

    /**
     * How long the dodge dash lasts.
     */
    public static final double DODGE_SECONDS = 0.16;

    /**
     * How long the player cannot be hurt after starting a dodge. A little
     * longer than the dash itself, so dodging "through" an attack feels fair.
     */
    public static final double DODGE_INVULNERABLE_SECONDS = 0.3;

    /**
     * Time between dodges.
     */
    public static final double DODGE_COOLDOWN_SECONDS = 1.0;

    /**
     * Length of the global cooldown shared by GCD abilities.
     */
    public static final double GCD_SECONDS = 1.2;

    /**
     * How early a GCD ability can be pressed and still be queued.
     */
    public static final double GCD_QUEUE_WINDOW_SECONDS = 0.3;

    /**
     * Radius of the test boss's hitbox (the Training Sentinel, defined in code).
     */
    public static final double BOSS_HITBOX_RADIUS = 48.0;

    /**
     * Radius of the test boss's body as drawn; a little bigger than its hitbox.
     */
    public static final double BOSS_VISUAL_RADIUS = 60.0;

    /**
     * The test boss's maximum health.
     */
    public static final double BOSS_MAX_HEALTH = 2500.0;

    /**
     * How long the boss waits before its first attack.
     */
    public static final double BOSS_OPENING_DELAY = 2.0;

    /**
     * How long a boss pauses (and cannot be damaged) between two phases.
     */
    public static final double PHASE_TRANSITION_SECONDS = 2.5;

    /**
     * The data file of the first boss, relative to the project folder.
     */
    public static final String FIRST_BOSS_FILE = "src/resources/bosses/ember_warden.txt";

    /**
     * The data files of every boss in the gauntlet, in the order they are fought.
     */
    public static final List<String> GAUNTLET_FILES =
        List.of(FIRST_BOSS_FILE,
                "src/resources/bosses/storm_herald.txt",
                "src/resources/bosses/astral_arbiter.txt");

    /**
     * How fast bosses walk during scripted moves, unless their file says otherwise.
     */
    public static final double BOSS_MOVE_SPEED = 220.0;

    /**
     * Extra Embers for defeating a milestone boss.
     */
    public static final int MILESTONE_BONUS = 30;

    /**
     * The folder holding the pixel-art sprite files.
     */
    public static final String SPRITE_FOLDER = "src/resources/sprites";

    /**
     * The sprite name of the player.
     */
    public static final String PLAYER_SPRITE = "player";

    /**
     * How many screen pixels each sprite pixel takes up, in virtual pixels.
     */
    public static final double PLAYER_SPRITE_SCALE = 2.0;

    /**
     * The file that keeps progress between runs, relative to the project folder.
     */
    public static final String SAVE_FILE = "mygame_save.txt";

    /**
     * Embers for defeating a boss, multiplied by the boss's number in the gauntlet.
     */
    public static final int EMBERS_PER_BOSS = 20;

    /**
     * Bonus Embers for defeating a boss without taking any damage.
     */
    public static final int FLAWLESS_BONUS = 10;

    /**
     * Bonus Embers for defeating a boss within SWIFT_SECONDS.
     */
    public static final int SWIFT_BONUS = 10;

    /**
     * The time limit for the swift bonus.
     */
    public static final double SWIFT_SECONDS = 90.0;

    /**
     * Bonus Embers for defeating every boss in the gauntlet.
     */
    public static final int GAUNTLET_BONUS = 50;

    /**
     * Reward rerolls in every run (before unlocks).
     */
    public static final int BASE_REROLLS = 2;

    /**
     * Reward choices offered after each boss.
     */
    public static final int REWARD_CHOICES = 3;

    /**
     * Seconds the victory or defeat message shows before the next screen.
     */
    public static final double RESULT_PAUSE_SECONDS = 2.0;

    /**
     * How many triggers in a row a chain may have (e.g. crit, bonus bolt,
     * explosion, explosion). Hits this deep cannot trigger anything more,
     * so every chain ends.
     */
    public static final int MAX_CHAIN_DEPTH = 4;

    /**
     * Damage of each bonus bolt fired by Arc Surge.
     */
    public static final double BONUS_BOLT_DAMAGE = 15.0;

    /**
     * Radius of a Volatile Rounds explosion.
     */
    public static final double EXPLOSION_RADIUS = 55.0;

    /**
     * Seconds a GCD combo stays open for its next step.
     */
    public static final double COMBO_WINDOW_SECONDS = 8.0;

    /**
     * Smallest window width allowed.
     */
    public static final double MIN_WINDOW_WIDTH = 640.0;

    /**
     * Smallest window height allowed (keeps the 16:9 shape with the width).
     */
    public static final double MIN_WINDOW_HEIGHT = 360.0;

    /**
     * Share of the screen the window may take up when it first opens.
     */
    public static final double START_SCREEN_SHARE = 0.85;

    private GameConfig()
    {
    }
}
