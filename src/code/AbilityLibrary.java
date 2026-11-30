import java.util.List;

/**
 * Builds the player's abilities. For now this is the fixed starting kit:
 * three GCD abilities, one offensive oGCD and one defensive oGCD, with the
 * sixth slot left empty.
 *
 * @author Connor Whitesell
 * @version 1.0
 */
public final class AbilityLibrary
{
    private static final double BOLT_DAMAGE          = 30.0;
    private static final double CLEAVE_DAMAGE        = 45.0;
    private static final double CLEAVE_RANGE         = 110.0;
    private static final double CLEAVE_HALF_ANGLE    = Math.toRadians(55.0);
    private static final double LANCE_DAMAGE         = 36.0;
    private static final double LANCE_LENGTH         = 420.0;
    private static final double LANCE_HALF_WIDTH     = 16.0;
    private static final double BURST_COOLDOWN       = 12.0;
    private static final double BURST_DAMAGE         = 18.0;
    private static final int    BURST_COUNT          = 5;
    private static final double BURST_SPREAD_DEGREES = 10.0;
    private static final double BARRIER_COOLDOWN     = 25.0;
    private static final double BARRIER_AMOUNT       = 40.0;
    private static final double BARRIER_SECONDS      = 6.0;

    private AbilityLibrary()
    {
    }

    /**
     * @return an ability bar holding the starting kit in slots 1 to 5
     */
    public static AbilityBar createStarterBar()
    {
        final AbilityBar bar;

        bar = new AbilityBar(GameConfig.GCD_SECONDS, GameConfig.GCD_QUEUE_WINDOW_SECONDS);

        bar.equip(0, createBolt());
        bar.equip(1, createCleave());
        bar.equip(2, createLance());
        bar.equip(3, createBurstShot());
        bar.equip(4, createBarrier());

        return bar;
    }

    /**
     * @return a GCD ability that fires one projectile at the mouse
     */
    public static Ability createBolt()
    {
        return new ProjectileAbility("Arcane Bolt", "Bolt", AbilityType.GCD, 0.0,
                                     BOLT_DAMAGE, 1, 0.0);
    }

    /**
     * @return a GCD ability that hits a short, wide cone towards the mouse
     */
    public static Ability createCleave()
    {
        return new AreaStrikeAbility("Cleave", "Cleave", AbilityType.GCD, 0.0, CLEAVE_DAMAGE,
                                     (origin, target, random) ->
                                         List.of(new ConeShape(origin,
                                                               target.subtract(origin).angle(),
                                                               CLEAVE_HALF_ANGLE,
                                                               CLEAVE_RANGE)));
    }

    /**
     * @return a GCD ability that instantly hits a long, thin line towards the mouse
     */
    public static Ability createLance()
    {
        return new AreaStrikeAbility("Piercing Lance", "Lance", AbilityType.GCD, 0.0, LANCE_DAMAGE,
                                     (origin, target, random) ->
                                         List.of(new LineShape(origin,
                                                               target.subtract(origin).angle(),
                                                               LANCE_LENGTH,
                                                               LANCE_HALF_WIDTH)));
    }

    /**
     * @return an offensive oGCD that fires a fan of projectiles
     */
    public static Ability createBurstShot()
    {
        return new ProjectileAbility("Burst Shot", "Burst", AbilityType.OGCD, BURST_COOLDOWN,
                                     BURST_DAMAGE, BURST_COUNT, BURST_SPREAD_DEGREES);
    }

    /**
     * @return a defensive oGCD that gives a damage-absorbing shield
     */
    public static Ability createBarrier()
    {
        return new ShieldAbility("Barrier", "Barrier", BARRIER_COOLDOWN,
                                 BARRIER_AMOUNT, BARRIER_SECONDS);
    }
}
