package ca.bcit.comp2522.termproject.mygame.combat;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ca.bcit.comp2522.termproject.mygame.attacks.BossLibrary;
import ca.bcit.comp2522.termproject.mygame.attacks.CircleShape;
import ca.bcit.comp2522.termproject.mygame.progression.Ability;
import ca.bcit.comp2522.termproject.mygame.progression.AbilityBar;
import ca.bcit.comp2522.termproject.mygame.progression.AbilityLibrary;
import ca.bcit.comp2522.termproject.mygame.progression.PlayerStats;
import ca.bcit.comp2522.termproject.mygame.progression.ProjectileAbility;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Checks how player hits are turned into damage: stats, critical hits,
 * on-hit effects, lifesteal and the Momentum synergy. Critical chance is
 * set to 0 or 100% so the results do not depend on luck.
 *
 * @author Connor Whitesell
 * @version 1.0
 */
class DamagePipelineTest
{
    private static final double DELTA = 1e-9;

    private CircularArena arena;
    private PlayerStats   stats;
    private AbilityBar    bar;
    private GameWorld     world;

    @BeforeEach
    void setUp()
    {
        arena = GameWorld.createStandardArena();
        stats = new PlayerStats();
        bar   = AbilityLibrary.createStarterBar();
        /* no critical hits unless a test asks for them */
        stats.addCritChance(-stats.getCritChance());
        world = new GameWorld(arena, BossLibrary.createTrainingSentinel(arena),
                              position -> new Player(position, bar, stats));
    }

    @Test
    void damageStatMultipliesHits()
    {
        stats.addDamage(0.5);

        hitBoss(100.0, null);

        assertEquals(150.0, bossDamageTaken(), DELTA);
    }

    @Test
    void criticalHitsUseCriticalDamage()
    {
        stats.addCritChance(1.0);

        hitBoss(100.0, null);

        assertEquals(100.0 * stats.getCritDamage(), bossDamageTaken(), DELTA);
    }

    @Test
    void abilityOnHitEffectIsAppliedToTheBoss()
    {
        final Ability bolt;

        bolt = AbilityLibrary.create(AbilityLibrary.FLAME_WAVE);

        hitBoss(10.0, bolt);

        assertTrue(world.getBoss().getStatusEffects().has(StatusType.BURN));
    }

    @Test
    void lifestealHealsAShareOfDamageDealt()
    {
        stats.addLifesteal(0.1);
        world.getPlayer().getHealth().damage(50.0);

        hitBoss(100.0, null);

        assertEquals(60.0, world.getPlayer().getHealth().getCurrent(), DELTA);
    }

    @Test
    void kindlingAddsCriticalChanceAgainstABurningBoss()
    {
        stats.addCritChanceVsBurning(1.0);

        hitBoss(100.0, null);
        assertEquals(100.0, bossDamageTaken(), DELTA);

        world.getBoss().applyStatus(new StatusEffect(StatusType.BURN, 1.0, 10.0));
        hitBoss(100.0, null);

        assertEquals(100.0 + 100.0 * stats.getCritDamage(), bossDamageTaken(), DELTA);
    }

    @Test
    void momentumCriticalHitsShortenOgcdCooldowns()
    {
        final Cooldown burst;

        stats.addCritChance(1.0);
        stats.addCritCooldownRefund(2.0);
        burst = bar.getAbility(3).getCooldown();
        burst.start();

        hitBoss(10.0, null);

        assertEquals(burst.getDuration() - 2.0, burst.getRemaining(), DELTA);
    }

    @Test
    void evolvedAbilityIsStronger()
    {
        final ProjectileAbility bolt;

        bolt = (ProjectileAbility) AbilityLibrary.create(AbilityLibrary.BOLT);
        bolt.levelUp();
        bolt.levelUp();
        bolt.evolve(bolt.getEvolutionOptions().get(0));

        /* level 3 (+50%) and Overcharge (x1.6) */
        assertEquals(30.0 * 1.5 * 1.6, bolt.getDamage(), DELTA);
        assertEquals(0.15, bolt.getCritChanceBonus(), DELTA);
    }

    @Test
    void barrageAddsProjectiles()
    {
        final ProjectileAbility burst;

        burst = (ProjectileAbility) AbilityLibrary.create(AbilityLibrary.BURST);
        burst.levelUp();
        burst.levelUp();
        burst.evolve(burst.getEvolutionOptions().get(0));

        assertEquals(9, burst.getProjectileCount());
    }

    /* hits the boss through the same path as an ability: a circle on the boss */
    private void hitBoss(final double  damage,
                         final Ability source)
    {
        world.strikeBoss(List.of(new CircleShape(world.getBoss().getPosition(), 10.0)), damage, source);
    }

    private double bossDamageTaken()
    {
        final Health health;

        health = world.getBoss().getHealth();

        return health.getMaximum() - health.getCurrent();
    }
}
