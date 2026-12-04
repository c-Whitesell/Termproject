package ca.bcit.comp2522.termproject.mygame.combat;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import org.junit.jupiter.api.Test;

import ca.bcit.comp2522.termproject.mygame.attacks.AttackDefinition;
import ca.bcit.comp2522.termproject.mygame.attacks.BossDataException;
import ca.bcit.comp2522.termproject.mygame.attacks.BossDefinition;
import ca.bcit.comp2522.termproject.mygame.attacks.BossLibrary;
import ca.bcit.comp2522.termproject.mygame.attacks.BossLoader;
import ca.bcit.comp2522.termproject.mygame.attacks.ShapeFactories;
import ca.bcit.comp2522.termproject.mygame.attacks.Targeting;
import ca.bcit.comp2522.termproject.mygame.engine.Controls;
import ca.bcit.comp2522.termproject.mygame.engine.InputState;
import ca.bcit.comp2522.termproject.mygame.engine.Vector2;
import ca.bcit.comp2522.termproject.mygame.progression.Ability;
import ca.bcit.comp2522.termproject.mygame.progression.AbilityLibrary;
import ca.bcit.comp2522.termproject.mygame.progression.RunState;
import ca.bcit.comp2522.termproject.mygame.progression.UnlockCatalog;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Checks the milestone features: scripted phases, boss movement, lethal
 * attacks, and retrying a fight without losing the run.
 *
 * @author Connor Whitesell
 * @version 1.0
 */
class MilestoneTest
{
    private static final double        TICK  = 1.0 / 60.0;
    private static final double        DELTA = 1e-6;
    private static final CircularArena ARENA = GameWorld.createStandardArena();

    /* a scripted boss: walk up, orb, wait, orb + ring, walk back, loop */
    private static final String SCRIPTED =
        "[boss]\n" +
        "name: Scripted\nhealth: 1000\nhitbox: 40\nsize: 50\nopening: 0.5\nspeed: 100\nmilestone: yes\n" +
        "[phase]\n" +
        "name: Only\nhealth: 1.0\n" +
        "script: move 0 -100, orb, wait 0.5, orb + ring, move 0 0\n" +
        "[attack orb]\n" +
        "name: Orb\nshape: circle 30\ntargeting: snapshot\ndamage: 1\nwindup: 1.0\nrecovery: 0.0\n" +
        "[attack ring]\n" +
        "name: Ring\nshape: donut 60 200\ntargeting: fixed\ndamage: 1\nwindup: 1.5\nrecovery: 0.0\n";

    @Test
    void scriptRunsInTheSameOrderEveryLoop() throws BossDataException
    {
        final GameWorld    world;
        final InputState   input;
        final List<String> started;
        int                lastCount;

        world     = new GameWorld(ARENA, load(SCRIPTED));
        input     = new InputState();
        started   = new ArrayList<>();
        lastCount = 0;

        /* keep the player alive and out of the way for two full loops */
        for(int i = 0; i < 60 * 14; i++)
        {
            world.getPlayer().getHealth().heal(100.0);
            world.update(TICK, input);

            if(world.getAttacks().size() > lastCount)
            {
                for(int j = lastCount; j < world.getAttacks().size(); j++)
                {
                    started.add(world.getAttacks().get(j).getDefinition().getName());
                }
            }

            lastCount = world.getAttacks().size();
        }

        assertTrue(started.size() >= 6, "Started: " + started);
        assertEquals(List.of("Orb", "Orb", "Ring", "Orb", "Orb", "Ring"), started.subList(0, 6));
    }

    @Test
    void bossWalksToItsSpot() throws BossDataException
    {
        final GameWorld  world;
        final InputState input;
        final Vector2    target;

        world  = new GameWorld(ARENA, load(SCRIPTED));
        input  = new InputState();
        target = ARENA.getCenter().add(0.0, -100.0);

        /* 0.5 s opening delay, then 100 pixels at 100 pixels per second */
        run(world, input, 0.5 + 0.5);
        assertTrue(world.getBoss().isMoving());

        run(world, input, 0.6);
        assertFalse(world.getBoss().isMoving());
        assertEquals(0.0, world.getBoss().getPosition().distanceTo(target), DELTA);
    }

    @Test
    void lethalAttackIgnoresShieldAndHealth()
    {
        final Player player;

        player = new Player(Vector2.ZERO, AbilityLibrary.createStarterBar());
        player.addShield(1000.0, 10.0);
        player.getStatusEffects().clear();

        player.takeLethalHit();

        assertTrue(player.isDefeated());
    }

    @Test
    void dodgeStillAvoidsALethalAttack()
    {
        final GameWorld        world;
        final InputState       input;
        final AttackDefinition lethal;

        world  = new GameWorld(ARENA, BossLibrary.createTrainingSentinel(ARENA));
        input  = new InputState();
        lethal = new AttackDefinition("Doom", Targeting.SNAPSHOT_PLAYER,
                                      ShapeFactories.circleOnTarget(500.0),
                                      0.0, 0.5, 0.0, 0.0).asLethal();

        world.startAttack(lethal);
        run(world, input, 0.4);
        input.keyPressed(Controls.DODGE);
        run(world, input, 0.2);

        assertFalse(world.getPlayer().isDefeated());
    }

    @Test
    void lethalStaysLethalWhenPaced()
    {
        final AttackDefinition lethal;

        lethal = new AttackDefinition("Doom", Targeting.FIXED, ShapeFactories.circleOnOrigin(10.0),
                                      0.0, 2.0, 0.0, 1.0).asLethal();

        assertTrue(lethal.withPace(0.5).isLethal());
        assertEquals(1.0, lethal.withPace(0.5).getWindupSeconds(), DELTA);
    }

    @Test
    void retryResetsTheBossButKeepsTheRunsBuildAndHealth() throws BossDataException
    {
        final RunState  run;
        final Ability   bolt;
        final GameWorld world;
        final double    startingHealth;

        run  = new RunState(UnlockCatalog.getDefaultUnlocks(), 2);
        bolt = run.getLoadout().getAbility(0);
        bolt.levelUp();

        world          = new GameWorld(ARENA, load(SCRIPTED), run::createPlayer);
        startingHealth = world.getPlayer().getHealth().getCurrent();

        world.getBoss().takeDamage(500.0);
        world.getPlayer().getHealth().damage(1e9);
        world.update(TICK, new InputState());
        assertEquals(EncounterState.PLAYER_DEFEATED, world.getState());

        run.recordFailedAttempt(world);
        world.restart();

        assertEquals(2, world.getAttempt());
        assertEquals(EncounterState.IN_PROGRESS, world.getState());
        assertEquals(1.0, world.getBoss().getHealth().getFraction(), DELTA);
        assertEquals(startingHealth, world.getPlayer().getHealth().getCurrent(), DELTA);
        assertEquals(2, run.getLoadout().getAbility(0).getLevel());
        assertEquals(2, run.getRerollsLeft());
    }

    @Test
    void scriptMistakesAreReported()
    {
        assertProblem(SCRIPTED.replace("orb + ring", "orb + rnig"), "unknown attack");
        assertProblem(SCRIPTED.replace("move 0 -100", "move 0"), "move X Y");
        assertProblem(SCRIPTED.replace("milestone: yes", "milestone: maybe"), "yes or no");
    }

    private static BossDefinition load(final String text) throws BossDataException
    {
        return BossLoader.load(new Scanner(text), ARENA, "test");
    }

    private static void assertProblem(final String text,
                                      final String expectedWords)
    {
        final BossDataException problem;

        problem = assertThrows(BossDataException.class, () -> load(text));

        assertTrue(problem.getMessage().contains(expectedWords), "Message was: " + problem.getMessage());
    }

    private static void run(final GameWorld  world,
                            final InputState input,
                            final double     seconds)
    {
        final int steps;

        steps = (int) Math.round(seconds / TICK);

        for(int i = 0; i < steps; i++)
        {
            world.update(TICK, input);
            input.endTick();
        }
    }
}
