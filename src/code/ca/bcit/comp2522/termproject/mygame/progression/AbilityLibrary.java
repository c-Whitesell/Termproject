package ca.bcit.comp2522.termproject.mygame.progression;

import java.util.List;

import ca.bcit.comp2522.termproject.mygame.attacks.ShapeFactories;
import ca.bcit.comp2522.termproject.mygame.combat.StatusEffect;
import ca.bcit.comp2522.termproject.mygame.combat.StatusType;
import ca.bcit.comp2522.termproject.mygame.engine.GameConfig;
import ca.bcit.comp2522.termproject.mygame.engine.GameEvent;

/**
 * Builds every ability in the game by its id, each with its two evolution
 * branches.
 *
 * A run starts with the five starting abilities equipped. The others are
 * offered as rewards, but only once they are unlocked (see UnlockCatalog).
 *
 * GCD combo: Arcane Bolt, then Piercing Lance (40% stronger), then Cleave
 * (80% stronger) or Flame Wave (60% stronger) as the finisher.
 *
 * @author Connor Whitesell
 * @version 1.0
 */
public final class AbilityLibrary
{
    /**
     * Arcane Bolt: GCD projectile.
     */
    public static final String BOLT = "bolt";

    /**
     * Cleave: GCD cone.
     */
    public static final String CLEAVE = "cleave";

    /**
     * Piercing Lance: GCD line.
     */
    public static final String LANCE = "lance";

    /**
     * Burst Shot: offensive oGCD.
     */
    public static final String BURST = "burst";

    /**
     * Barrier: defensive oGCD.
     */
    public static final String BARRIER = "barrier";

    /**
     * Flame Wave: GCD cone that burns.
     */
    public static final String FLAME_WAVE = "flame_wave";

    /**
     * Second Wind: healing oGCD.
     */
    public static final String SECOND_WIND = "second_wind";

    /**
     * Shatter: utility oGCD that makes the boss vulnerable.
     */
    public static final String SHATTER = "shatter";

    /**
     * Phase Step: mobility oGCD.
     */
    public static final String PHASE_STEP = "phase_step";

    private static final List<String> ALL_IDS =
        List.of(BOLT, CLEAVE, LANCE, BURST, BARRIER, FLAME_WAVE, SECOND_WIND, SHATTER, PHASE_STEP);

    private static final List<String> STARTING_LOADOUT =
        List.of(BOLT, CLEAVE, LANCE, BURST, BARRIER);

    private AbilityLibrary()
    {
    }

    /**
     * @return the id of every ability (read-only)
     */
    public static List<String> getAllIds()
    {
        return ALL_IDS;
    }

    /**
     * @return the ids of the abilities every run starts with, in slot order (read-only)
     */
    public static List<String> getStartingLoadout()
    {
        return STARTING_LOADOUT;
    }

    /**
     * @return an ability bar holding the starting abilities in slots 1 to 5
     */
    public static AbilityBar createStarterBar()
    {
        final AbilityBar bar;

        bar = new AbilityBar(GameConfig.GCD_SECONDS, GameConfig.GCD_QUEUE_WINDOW_SECONDS);

        for(int i = 0; i < STARTING_LOADOUT.size(); i++)
        {
            bar.equip(i, create(STARTING_LOADOUT.get(i)));
        }

        return bar;
    }

    /**
     * Builds a new level 1 copy of an ability.
     *
     * @param id the ability's id
     * @return the ability
     * @throws IllegalArgumentException if no ability has that id
     */
    public static Ability create(final String id)
    {
        switch(id)
        {
            case BOLT:
                return createBolt();

            case CLEAVE:
                return createCleave();

            case LANCE:
                return createLance();

            case BURST:
                return createBurstShot();

            case BARRIER:
                return createBarrier();

            case FLAME_WAVE:
                return createFlameWave();

            case SECOND_WIND:
                return createSecondWind();

            case SHATTER:
                return createShatter();

            case PHASE_STEP:
                return createPhaseStep();

            default:
                throw new IllegalArgumentException("There is no ability with the id " + id);
        }
    }

    private static Ability createBolt()
    {
        final Ability bolt;

        bolt = new ProjectileAbility(BOLT, "Arcane Bolt", "Bolt", AbilityType.GCD, 0.0, 30.0, 1, 0.0);
        bolt.addEvolutionOption(new Evolution("Overcharge", "Hits 60% harder with +15% critical chance.")
                                    .withPower(1.6)
                                    .withCritChance(0.15));
        bolt.addEvolutionOption(new Evolution("Corruption", "Bolts set the boss on fire (6 damage/s).")
                                    .withOnHitEffect(new StatusEffect(StatusType.BURN, 6.0, 4.0)));

        bolt.setUseEvent(GameEvent.ABILITY_ZAP);

        return bolt;
    }

    private static Ability createCleave()
    {
        final Ability cleave;

        cleave = new AreaStrikeAbility(CLEAVE, "Cleave", "Cleave", AbilityType.GCD, AbilityCategory.DAMAGE,
                                       0.0, 45.0, ShapeFactories.coneTowardTarget(55.0, 110.0),
                                       "a short, wide cone in front of you");
        cleave.addEvolutionOption(new Evolution("Executioner", "Hits 50% harder with +20% critical chance.")
                                      .withPower(1.5)
                                      .withCritChance(0.20));
        cleave.addEvolutionOption(new Evolution("Bloodletter", "Each hit restores 5 health.")
                                      .withHealOnHit(5.0));

        cleave.setCombo(LANCE, "Piercing Lance", 1.8);
        cleave.setUseEvent(GameEvent.ABILITY_SLASH);

        return cleave;
    }

    private static Ability createLance()
    {
        final Ability lance;

        lance = new AreaStrikeAbility(LANCE, "Piercing Lance", "Lance", AbilityType.GCD, AbilityCategory.DAMAGE,
                                      0.0, 36.0, ShapeFactories.lineTowardTarget(420.0, 16.0),
                                      "a long, thin line towards the mouse");
        lance.addEvolutionOption(new Evolution("Impale", "Hits leave the boss vulnerable (+20% damage taken).")
                                     .withOnHitEffect(new StatusEffect(StatusType.VULNERABLE, 0.2, 5.0)));
        lance.addEvolutionOption(new Evolution("Railgun", "Hits 70% harder.")
                                     .withPower(1.7));

        lance.setCombo(BOLT, "Arcane Bolt", 1.4);
        lance.setUseEvent(GameEvent.ABILITY_BEAM);

        return lance;
    }

    private static Ability createBurstShot()
    {
        final Ability burst;

        burst = new ProjectileAbility(BURST, "Burst Shot", "Burst", AbilityType.OGCD, 12.0, 18.0, 5, 10.0);
        burst.addEvolutionOption(new Evolution("Barrage", "Fires 4 more projectiles.")
                                     .withExtraProjectiles(4));
        burst.addEvolutionOption(new Evolution("Cinder Shot", "Projectiles set the boss on fire (4 damage/s).")
                                     .withOnHitEffect(new StatusEffect(StatusType.BURN, 4.0, 4.0)));

        burst.setUseEvent(GameEvent.ABILITY_VOLLEY);

        return burst;
    }

    private static Ability createBarrier()
    {
        final Ability barrier;

        barrier = new ShieldAbility(BARRIER, "Barrier", "Barrier", 25.0, 40.0, 6.0);
        barrier.addEvolutionOption(new Evolution("Bulwark", "The shield is 60% stronger.")
                                       .withPower(1.6));
        barrier.addEvolutionOption(new Evolution("Renewal", "Also restores 20 health.")
                                       .withHealOnUse(20.0));

        barrier.setUseEvent(GameEvent.ABILITY_SHIELD);

        return barrier;
    }

    private static Ability createFlameWave()
    {
        final Ability wave;

        wave = new AreaStrikeAbility(FLAME_WAVE, "Flame Wave", "Flame", AbilityType.GCD, AbilityCategory.DAMAGE,
                                     0.0, 28.0, ShapeFactories.coneTowardTarget(30.0, 240.0),
                                     "a long cone that sets the boss on fire (5 damage/s)");
        wave.setBaseOnHitEffect(new StatusEffect(StatusType.BURN, 5.0, 4.0));
        wave.addEvolutionOption(new Evolution("Inferno", "Hits 50% harder.")
                                    .withPower(1.5));
        wave.addEvolutionOption(new Evolution("Wildfire", "The burn is twice as strong and lasts longer.")
                                    .withOnHitEffect(new StatusEffect(StatusType.BURN, 10.0, 5.0)));

        wave.setCombo(LANCE, "Piercing Lance", 1.6);
        wave.setUseEvent(GameEvent.ABILITY_FIRE);

        return wave;
    }

    private static Ability createSecondWind()
    {
        final Ability heal;

        heal = new HealAbility(SECOND_WIND, "Second Wind", "Wind", 40.0, 25.0);
        heal.addEvolutionOption(new Evolution("Rejuvenate", "Heals 60% more.")
                                    .withPower(1.6));
        heal.addEvolutionOption(new Evolution("Quick Recovery", "Cooldown 40% shorter.")
                                    .withCooldown(0.6));

        heal.setUseEvent(GameEvent.ABILITY_HEAL);

        return heal;
    }

    private static Ability createShatter()
    {
        final Ability shatter;

        shatter = new AreaStrikeAbility(SHATTER, "Shatter", "Shatter", AbilityType.OGCD, AbilityCategory.UTILITY,
                                        20.0, 60.0, ShapeFactories.circleOnOrigin(140.0),
                                        "everything around you and leaves the boss vulnerable (+25% damage taken)");
        shatter.setBaseOnHitEffect(new StatusEffect(StatusType.VULNERABLE, 0.25, 6.0));
        shatter.addEvolutionOption(new Evolution("Fracture", "Cooldown 40% shorter.")
                                       .withCooldown(0.6));
        shatter.addEvolutionOption(new Evolution("Devastate", "Hits 80% harder.")
                                       .withPower(1.8));

        shatter.setUseEvent(GameEvent.ABILITY_SHATTER);

        return shatter;
    }

    private static Ability createPhaseStep()
    {
        final Ability step;

        step = new BlinkAbility(PHASE_STEP, "Phase Step", "Step", 10.0, 170.0);
        step.addEvolutionOption(new Evolution("Quick Step", "Cooldown 50% shorter.")
                                    .withCooldown(0.5));
        step.addEvolutionOption(new Evolution("Mending Step", "Each blink restores 10 health.")
                                    .withHealOnUse(10.0));

        step.setUseEvent(GameEvent.ABILITY_BLINK);

        return step;
    }
}
