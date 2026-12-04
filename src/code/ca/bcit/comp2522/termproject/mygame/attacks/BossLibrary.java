package ca.bcit.comp2522.termproject.mygame.attacks;

import java.util.ArrayList;
import java.util.List;

import ca.bcit.comp2522.termproject.mygame.combat.CircularArena;
import ca.bcit.comp2522.termproject.mygame.engine.GameConfig;

/**
 * Bosses defined in code. The real bosses are loaded from data files by
 * BossLoader; the Training Sentinel lives here as a built-in boss that is
 * always available, used for testing and as a fallback if a boss file is
 * missing or broken.
 *
 * @author Connor Whitesell
 * @version 1.0
 */
public final class BossLibrary
{
    private static final String SENTINEL_NAME    = "Training Sentinel";
    private static final String SENTINEL_COLOR   = "#5b2b3c";
    private static final double ORB_RADIUS       = 85.0;
    private static final double RING_SAFE_RADIUS = 120.0;
    private static final double FANG_HALF_ANGLE  = 40.0;
    private static final double FANG_RANGE       = 360.0;
    private static final double RAY_LENGTH       = 380.0;
    private static final double RAY_HALF_WIDTH   = 36.0;
    private static final int    METEOR_COUNT     = 6;
    private static final double METEOR_RADIUS    = 75.0;

    private BossLibrary()
    {
    }

    /**
     * Builds the test boss: one phase, with one attack of each shape and
     * targeting type.
     *
     * @param arena the arena the fight takes place in
     * @return the boss definition
     */
    public static BossDefinition createTrainingSentinel(final CircularArena arena)
    {
        final List<AttackDefinition> attacks;
        final BossPhase              phase;

        attacks = new ArrayList<>();

        attacks.add(new AttackDefinition("Seeking Orb", Targeting.TRACK_PLAYER,
                                         ShapeFactories.circleOnTarget(ORB_RADIUS),
                                         30.0, 2.0, 0.6, 0.6));
        attacks.add(new AttackDefinition("Ring of Ruin", Targeting.FIXED,
                                         ShapeFactories.donutOnOrigin(RING_SAFE_RADIUS,
                                                                      arena.getRadius() * 2.0),
                                         35.0, 2.4, 0.0, 0.8));
        attacks.add(new AttackDefinition("Sweeping Fang", Targeting.SNAPSHOT_PLAYER,
                                         ShapeFactories.coneTowardTarget(FANG_HALF_ANGLE, FANG_RANGE),
                                         30.0, 1.7, 0.0, 0.6));
        attacks.add(new AttackDefinition("Piercing Ray", Targeting.SNAPSHOT_PLAYER,
                                         ShapeFactories.lineTowardTarget(RAY_LENGTH, RAY_HALF_WIDTH),
                                         25.0, 1.5, 0.0, 0.5));
        attacks.add(new AttackDefinition("Meteor Scatter", Targeting.FIXED,
                                         ShapeFactories.scatter(arena, METEOR_COUNT, METEOR_RADIUS),
                                         30.0, 2.2, 0.0, 0.8));

        phase = new BossPhase("Training", 1.0, attacks, new ArrayList<>(), 0.0);

        return new BossDefinition(SENTINEL_NAME,
                                  GameConfig.BOSS_MAX_HEALTH,
                                  GameConfig.BOSS_HITBOX_RADIUS,
                                  GameConfig.BOSS_VISUAL_RADIUS,
                                  GameConfig.BOSS_OPENING_DELAY,
                                  SENTINEL_COLOR,
                                  List.of(phase));
    }
}
