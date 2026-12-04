package ca.bcit.comp2522.termproject.mygame.combat;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ca.bcit.comp2522.termproject.mygame.attacks.AttackDefinition;
import ca.bcit.comp2522.termproject.mygame.attacks.BossDefinition;
import ca.bcit.comp2522.termproject.mygame.attacks.BossPhase;
import ca.bcit.comp2522.termproject.mygame.attacks.CircleShape;
import ca.bcit.comp2522.termproject.mygame.attacks.ShapeFactories;
import ca.bcit.comp2522.termproject.mygame.attacks.Targeting;
import ca.bcit.comp2522.termproject.mygame.engine.GameConfig;
import ca.bcit.comp2522.termproject.mygame.engine.InputState;
import ca.bcit.comp2522.termproject.mygame.engine.Vector2;
import ca.bcit.comp2522.termproject.mygame.progression.Ability;
import ca.bcit.comp2522.termproject.mygame.progression.AbilityLibrary;
import ca.bcit.comp2522.termproject.mygame.progression.Passive;
import ca.bcit.comp2522.termproject.mygame.progression.PassiveLibrary;
import ca.bcit.comp2522.termproject.mygame.progression.PlayerStats;
import ca.bcit.comp2522.termproject.mygame.progression.RunState;
import ca.bcit.comp2522.termproject.mygame.progression.SynergyGuide;
import ca.bcit.comp2522.termproject.mygame.progression.UnlockCatalog;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Checks the trigger synergies (Arc Surge, Volatile Rounds, Combustion,
 * Chain Reaction), that every chain of triggers ends, and the synergy hints.
 *
 * @author Connor Whitesell
 * @version 1.0
 */
class TriggerChainTest
{
    private static final double TICK  = 1.0 / 60.0;
    private static final double DELTA = 1e-9;

    private PlayerStats stats;
    private GameWorld   world;
    private InputState  input;

    @BeforeEach
    void setUp()
    {
        final CircularArena arena;

        arena = GameWorld.createStandardArena();
        stats = new PlayerStats();
        input = new InputState();

        /* no critical hits unless a test asks for them */
        stats.addCritChance(-stats.getCritChance());
        world = new GameWorld(arena, createDummy(),
                              position -> new Player(position, AbilityLibrary.createStarterBar(), stats));
    }

    @Test
    void arcSurgeCriticalHitFiresBonusBolts()
    {
        stats.addCritChance(1.0);
        stats.addCritBonusBolts(2);

        strikeBoss(10.0);
        world.update(TICK, input);

        assertEquals(2, world.getProjectiles().size());
        assertEquals(1, world.getProjectiles().get(0).getChainDepth());
    }

    @Test
    void noBonusBoltsWithoutACriticalHit()
    {
        stats.addCritBonusBolts(2);

        strikeBoss(10.0);
        world.update(TICK, input);

        assertTrue(world.getProjectiles().isEmpty());
    }

    @Test
    void volatileProjectileExplodesForHalfItsDamage()
    {
        stats.addExplosionShare(0.5);

        world.addProjectile(new Projectile(world.getBoss().getHitboxCenter(), Vector2.ZERO, 7.0, 100.0, 1.0, null));
        world.update(TICK, input);

        assertEquals(150.0, bossDamageTaken(), DELTA);
        assertFalse(world.getFlashes().isEmpty());
    }

    @Test
    void combustionNeedsABurningBoss()
    {
        final double withoutBurn;

        stats.addCritChance(1.0);
        stats.addCombustion(4.0);

        strikeBoss(100.0);
        withoutBurn = bossDamageTaken();
        assertEquals(100.0 * stats.getCritDamage(), withoutBurn, DELTA);

        world.getBoss().applyStatus(new StatusEffect(StatusType.BURN, 5.0, 10.0));
        strikeBoss(100.0);

        assertTrue(bossDamageTaken() - withoutBurn > 100.0 * stats.getCritDamage());
    }

    @Test
    void everyChainEndsEvenWithEverySynergyAtFullStrength()
    {
        int mostProjectiles;

        stats.addCritChance(1.0);
        stats.addCritBonusBolts(2);
        stats.addExplosionShare(1.0);
        stats.addChainReaction(1.0);
        stats.addCombustion(4.0);
        world.getBoss().applyStatus(new StatusEffect(StatusType.BURN, 5.0, 100.0));

        strikeBoss(10.0);
        mostProjectiles = 0;

        for(int i = 0; i < 60 * 5; i++)
        {
            world.update(TICK, input);
            mostProjectiles = Math.max(mostProjectiles, world.getProjectiles().size());

            for(final Projectile projectile : world.getProjectiles())
            {
                assertTrue(projectile.getChainDepth() <= GameConfig.MAX_CHAIN_DEPTH);
            }
        }

        /* the chain has burned out: nothing is left flying */
        assertTrue(world.getProjectiles().isEmpty());
        assertTrue(mostProjectiles < 100, "Most projectiles at once: " + mostProjectiles);
    }

    @Test
    void chainReactionIsOnlyOfferedAfterVolatileRounds()
    {
        final RunState run;
        final Passive  chainReaction;
        final Passive  volatileRounds;

        run            = new RunState(UnlockCatalog.getDefaultUnlocks(), 2);
        chainReaction  = findPassive(PassiveLibrary.CHAIN_REACTION);
        volatileRounds = findPassive(PassiveLibrary.VOLATILE);

        assertFalse(chainReaction.isAvailableTo(run));

        run.addPassive(volatileRounds);

        assertTrue(chainReaction.isAvailableTo(run));
    }

    @Test
    void synergyGuideHintsAtMissingPartnersAndShowsActiveOnes()
    {
        final RunState run;
        final Ability  wave;

        run = new RunState(UnlockCatalog.getDefaultUnlocks(), 2);
        run.addPassive(findPassive(PassiveLibrary.KINDLING));

        assertTrue(SynergyGuide.describe(run).get(0).contains("needs a burn"));

        wave = AbilityLibrary.create(AbilityLibrary.FLAME_WAVE);
        run.addAbility(wave);

        assertTrue(SynergyGuide.describe(run).get(0).contains("your burns raise"));
    }

    @Test
    void buildWithoutSynergiesHasNoLines()
    {
        assertTrue(SynergyGuide.describe(new RunState(UnlockCatalog.getDefaultUnlocks(), 2)).isEmpty());
    }

    /* a boss with a huge amount of health that never attacks during a test */
    private static BossDefinition createDummy()
    {
        final AttackDefinition poke;
        final BossPhase        phase;

        poke  = new AttackDefinition("Poke", Targeting.FIXED, ShapeFactories.circleOnOrigin(10.0),
                                     0.0, 1.0, 0.0, 1.0);
        phase = new BossPhase("Only", 1.0, List.of(poke), List.of(), 0.0);

        return new BossDefinition("Dummy", 1e9, 40.0, 50.0, 1000.0, "#808080", List.of(phase));
    }

    private void strikeBoss(final double damage)
    {
        world.strikeBoss(List.of(new CircleShape(world.getBoss().getPosition(), 10.0)), damage, null);
    }

    private double bossDamageTaken()
    {
        final Health health;

        health = world.getBoss().getHealth();

        return health.getMaximum() - health.getCurrent();
    }

    private static Passive findPassive(final String id)
    {
        return PassiveLibrary.getAll()
                             .stream()
                             .filter(passive -> passive.getId().equals(id))
                             .findFirst()
                             .orElseThrow();
    }
}
