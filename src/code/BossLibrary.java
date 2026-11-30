import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Builds the bosses. For now there is only a test boss that stands in the
 * middle of the arena and uses one attack of each shape and targeting type.
 *
 * @author Connor Whitesell
 * @version 1.0
 */
public final class BossLibrary
{
    private static final String SENTINEL_NAME    = "Training Sentinel";
    private static final double ORB_RADIUS       = 85.0;
    private static final double RING_SAFE_RADIUS = 120.0;
    private static final double FANG_HALF_ANGLE  = Math.toRadians(40.0);
    private static final double FANG_RANGE       = 360.0;
    private static final double RAY_LENGTH       = 380.0;
    private static final double RAY_HALF_WIDTH   = 36.0;
    private static final int    METEOR_COUNT     = 6;
    private static final double METEOR_RADIUS    = 75.0;
    // meteors land within this share of the arena radius
    private static final double METEOR_SPREAD    = 0.85;

    private BossLibrary()
    {
    }

    /**
     * Builds the test boss in the middle of an arena.
     *
     * @param arena the arena the fight takes place in
     * @return the boss
     */
    public static Boss createTrainingSentinel(final CircularArena arena)
    {
        final List<AttackDefinition> attacks;

        attacks = new ArrayList<>();
        attacks.add(createSeekingOrb());
        attacks.add(createRingOfRuin(arena));
        attacks.add(createSweepingFang());
        attacks.add(createPiercingRay());
        attacks.add(createMeteorScatter(arena));

        return new Boss(SENTINEL_NAME,
                        arena.getCenter(),
                        GameConfig.BOSS_HITBOX_RADIUS,
                        GameConfig.BOSS_VISUAL_RADIUS,
                        GameConfig.BOSS_MAX_HEALTH,
                        attacks,
                        GameConfig.BOSS_OPENING_DELAY);
    }

    // a circle that follows the player, then locks just before landing
    private static AttackDefinition createSeekingOrb()
    {
        return new AttackDefinition("Seeking Orb", Targeting.TRACK_PLAYER,
                                    (origin, target, random) ->
                                        List.of(new CircleShape(target, ORB_RADIUS)),
                                    30.0, 2.0, 0.6, 0.6);
    }

    // a ring covering everything except the area right next to the boss
    private static AttackDefinition createRingOfRuin(final CircularArena arena)
    {
        return new AttackDefinition("Ring of Ruin", Targeting.FIXED,
                                    (origin, target, random) ->
                                        List.of(new DonutShape(origin,
                                                               RING_SAFE_RADIUS,
                                                               arena.getRadius() * 2.0)),
                                    35.0, 2.4, 0.0, 0.8);
    }

    // a wide cone aimed where the player stood when it appeared
    private static AttackDefinition createSweepingFang()
    {
        return new AttackDefinition("Sweeping Fang", Targeting.SNAPSHOT_PLAYER,
                                    (origin, target, random) ->
                                        List.of(new ConeShape(origin,
                                                              target.subtract(origin).angle(),
                                                              FANG_HALF_ANGLE,
                                                              FANG_RANGE)),
                                    30.0, 1.7, 0.0, 0.6);
    }

    // a line aimed where the player stood when it appeared
    private static AttackDefinition createPiercingRay()
    {
        return new AttackDefinition("Piercing Ray", Targeting.SNAPSHOT_PLAYER,
                                    (origin, target, random) ->
                                        List.of(new LineShape(origin,
                                                              target.subtract(origin).angle(),
                                                              RAY_LENGTH,
                                                              RAY_HALF_WIDTH)),
                                    25.0, 1.5, 0.0, 0.5);
    }

    // several circles at random spots: the player must find a gap
    private static AttackDefinition createMeteorScatter(final CircularArena arena)
    {
        return new AttackDefinition("Meteor Scatter", Targeting.FIXED,
                                    (origin, target, random) -> randomCircles(arena, random),
                                    30.0, 2.2, 0.0, 0.8);
    }

    private static List<AttackShape> randomCircles(final CircularArena arena,
                                                   final Random        random)
    {
        final List<AttackShape> circles;

        circles = new ArrayList<>();

        for(int i = 0; i < METEOR_COUNT; i++)
        {
            final double angle;
            final double distance;

            angle = random.nextDouble() * 2.0 * Math.PI;
            // square root spreads points evenly over the area instead of
            // bunching them near the centre
            distance = Math.sqrt(random.nextDouble()) * arena.getRadius() * METEOR_SPREAD;

            circles.add(new CircleShape(arena.getCenter().add(Vector2.fromAngle(angle).multiply(distance)),
                                        METEOR_RADIUS));
        }

        return circles;
    }
}
