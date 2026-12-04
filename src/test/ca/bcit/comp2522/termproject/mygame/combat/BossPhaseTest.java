package ca.bcit.comp2522.termproject.mygame.combat;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ca.bcit.comp2522.termproject.mygame.attacks.AttackDefinition;
import ca.bcit.comp2522.termproject.mygame.attacks.BossDefinition;
import ca.bcit.comp2522.termproject.mygame.attacks.BossPhase;
import ca.bcit.comp2522.termproject.mygame.attacks.ShapeFactories;
import ca.bcit.comp2522.termproject.mygame.attacks.Targeting;
import ca.bcit.comp2522.termproject.mygame.engine.Controls;
import ca.bcit.comp2522.termproject.mygame.engine.GameConfig;
import ca.bcit.comp2522.termproject.mygame.engine.InputState;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Checks boss phase changes, transition invulnerability, combos and attacks
 * that apply status effects, using a small two-phase boss.
 *
 * @author Connor Whitesell
 * @version 1.0
 */
class BossPhaseTest
{
    private static final double TICK       = 1.0 / 60.0;
    private static final double DELTA      = 1e-9;
    private static final double MAX_HEALTH = 1000.0;

    private GameWorld  world;
    private InputState input;
    private Boss       boss;

    @BeforeEach
    void setUp()
    {
        final CircularArena arena;

        arena = GameWorld.createStandardArena();
        world = new GameWorld(arena, createTwoPhaseBoss());
        input = new InputState();
        boss  = world.getBoss();
    }

    @Test
    void bossStartsInPhaseOne()
    {
        assertEquals(1, boss.getPhaseNumber());
        assertEquals(2, boss.getPhaseCount());
        assertFalse(boss.isTransitioning());
    }

    @Test
    void reachingTheThresholdStartsATransition()
    {
        boss.takeDamage(MAX_HEALTH * 0.5);
        run(TICK);

        assertEquals(2, boss.getPhaseNumber());
        assertTrue(boss.isTransitioning());
    }

    @Test
    void bossCannotBeDamagedDuringTheTransition()
    {
        boss.takeDamage(MAX_HEALTH * 0.5);
        run(TICK);

        assertEquals(0.0, boss.takeDamage(100.0), DELTA);

        run(GameConfig.PHASE_TRANSITION_SECONDS);

        assertFalse(boss.isTransitioning());
        assertEquals(100.0, boss.takeDamage(100.0), DELTA);
    }

    @Test
    void secondPhaseUsesItsComboAfterTheTransition()
    {
        boss.takeDamage(MAX_HEALTH * 0.5);
        run(TICK);
        run(GameConfig.PHASE_TRANSITION_SECONDS + 1.0);

        /* the second phase always uses its two-attack combo */
        assertEquals(2, world.getAttacks().size());
    }

    @Test
    void landedAttackAppliesItsStatusEffect()
    {
        /* the first phase's only attack is a burning circle on the player */
        run(0.5 + 1.0 + TICK);

        assertTrue(world.getPlayer().getStatusEffects().has(StatusType.BURN));
    }

    @Test
    void dodgedAttackDoesNotApplyItsStatusEffect()
    {
        run(1.4);
        input.keyPressed(Controls.DODGE);
        run(0.3);

        assertFalse(world.getPlayer().getStatusEffects().has(StatusType.BURN));
    }

    /* phase 1 at full health; phase 2 from half health, always using a combo */
    private static BossDefinition createTwoPhaseBoss()
    {
        final AttackDefinition             burningOrb;
        final AttackDefinition             wideOrb;
        final List<List<AttackDefinition>> combos;
        final List<BossPhase>              phases;

        burningOrb = new AttackDefinition("Burning Orb", Targeting.SNAPSHOT_PLAYER,
                                          ShapeFactories.circleOnTarget(60.0),
                                          10.0, 1.0, 0.0, 1.0,
                                          new StatusEffect(StatusType.BURN, 2.0, 3.0));
        wideOrb    = new AttackDefinition("Wide Orb", Targeting.SNAPSHOT_PLAYER,
                                          ShapeFactories.circleOnTarget(120.0),
                                          10.0, 1.5, 0.0, 1.0);

        combos = new ArrayList<>();
        combos.add(List.of(burningOrb, wideOrb));

        phases = new ArrayList<>();
        phases.add(new BossPhase("One", 1.0, List.of(burningOrb), new ArrayList<>(), 0.0));
        phases.add(new BossPhase("Two", 0.5, List.of(wideOrb), combos, 1.0));

        return new BossDefinition("Phase Tester", MAX_HEALTH, 40.0, 50.0, 0.5, "#123456", phases);
    }

    private void run(final double seconds)
    {
        final int steps;

        steps = Math.max(1, (int) Math.round(seconds / TICK));

        for(int i = 0; i < steps; i++)
        {
            world.update(TICK, input);
            input.endTick();
        }
    }
}
