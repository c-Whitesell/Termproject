package ca.bcit.comp2522.termproject.mygame.combat;

import java.util.List;
import javafx.scene.input.KeyCode;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ca.bcit.comp2522.termproject.mygame.attacks.AttackDefinition;
import ca.bcit.comp2522.termproject.mygame.attacks.BossLibrary;
import ca.bcit.comp2522.termproject.mygame.attacks.CircleShape;
import ca.bcit.comp2522.termproject.mygame.attacks.Targeting;
import ca.bcit.comp2522.termproject.mygame.engine.GameConfig;
import ca.bcit.comp2522.termproject.mygame.engine.InputState;
import ca.bcit.comp2522.termproject.mygame.engine.Vector2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Plays short pieces of a real encounter to check dodging, invulnerability,
 * shields, attack timing and attack tracking.
 *
 * @author Connor Whitesell
 * @version 1.0
 */
class CombatTest
{
    private static final double TICK   = 1.0 / 60.0;
    private static final double DELTA  = 1e-9;
    private static final double DAMAGE = 20.0;

    private GameWorld  world;
    private InputState input;
    private Player     player;

    @BeforeEach
    void setUp()
    {
        final CircularArena arena;

        arena  = GameWorld.createStandardArena();
        world  = new GameWorld(arena, BossLibrary.createTrainingSentinel(arena));
        input  = new InputState();
        player = world.getPlayer();
        /* aim at the player's own position so nothing else changes */
        input.mouseMoved(player.getPosition().add(0.0, -100.0));
    }

    @Test
    void attackLandsOnPlayerStandingInItAfterTheWindup()
    {
        world.startAttack(circleOnPlayer(Targeting.SNAPSHOT_PLAYER, 0.5, 0.0));

        run(0.4);
        assertEquals(GameConfig.PLAYER_MAX_HEALTH, health(), DELTA);

        run(0.2);
        assertEquals(GameConfig.PLAYER_MAX_HEALTH - DAMAGE, health(), DELTA);
        assertTrue(world.getAttacks().isEmpty());
    }

    @Test
    void walkingOutOfASnapshotAttackAvoidsIt()
    {
        world.startAttack(circleOnPlayer(Targeting.SNAPSHOT_PLAYER, 0.8, 0.0));

        input.keyPressed(KeyCode.D);
        run(0.9);

        assertEquals(GameConfig.PLAYER_MAX_HEALTH, health(), DELTA);
    }

    @Test
    void trackingAttackFollowsThePlayerUntilItLocks()
    {
        world.startAttack(circleOnPlayer(Targeting.TRACK_PLAYER, 2.0, 0.5));

        /* walking during the tracking part does not help: it follows */
        input.keyPressed(KeyCode.D);
        run(1.4);
        input.keyReleased(KeyCode.D);
        run(0.7);

        assertEquals(GameConfig.PLAYER_MAX_HEALTH - DAMAGE, health(), DELTA);
    }

    @Test
    void walkingAfterATrackingAttackLocksAvoidsIt()
    {
        world.startAttack(circleOnPlayer(Targeting.TRACK_PLAYER, 2.0, 0.6));

        run(1.5);
        input.keyPressed(KeyCode.A);
        run(0.6);

        assertEquals(GameConfig.PLAYER_MAX_HEALTH, health(), DELTA);
    }

    @Test
    void dodgeGivesInvulnerabilityThatWearsOff()
    {
        press(KeyCode.SPACE);

        assertTrue(player.isInvulnerable());
        assertEquals(0.0, player.takeDamage(DAMAGE), DELTA);

        run(GameConfig.DODGE_INVULNERABLE_SECONDS);

        assertFalse(player.isInvulnerable());
        assertEquals(DAMAGE, player.takeDamage(DAMAGE), DELTA);
    }

    @Test
    void dodgingAsAnAttackLandsAvoidsTheDamage()
    {
        /* the attack is too big to walk out of in time */
        world.startAttack(new AttackDefinition("Huge", Targeting.SNAPSHOT_PLAYER,
                                               (origin, target, random) ->
                                                   List.of(new CircleShape(target, 500.0)),
                                               DAMAGE, 0.5, 0.0, 0.0));
        run(0.4);
        press(KeyCode.SPACE);
        run(0.2);

        assertEquals(GameConfig.PLAYER_MAX_HEALTH, health(), DELTA);
    }

    @Test
    void dodgeMovesFartherThanWalkingAndHasACooldown()
    {
        final Vector2 start;

        input.keyPressed(KeyCode.D);
        start = player.getPosition();
        press(KeyCode.SPACE);
        run(GameConfig.DODGE_SECONDS);

        /* walking alone would cover PLAYER_SPEED * time */
        assertTrue(player.getPosition().distanceTo(start) >
                   GameConfig.PLAYER_SPEED * GameConfig.DODGE_SECONDS * 2.0);
        assertFalse(player.getDodgeCooldown().isReady());
    }

    @Test
    void shieldAbsorbsDamageBeforeHealth()
    {
        player.addShield(15.0, 5.0);

        assertEquals(DAMAGE - 15.0, player.takeDamage(DAMAGE), DELTA);
        assertEquals(0.0, player.getShield(), DELTA);
    }

    @Test
    void shieldExpires()
    {
        player.addShield(15.0, 0.5);
        run(0.6);

        assertEquals(0.0, player.getShield(), DELTA);
    }

    @Test
    void severalAttacksCanBeActiveAtOnce()
    {
        world.startAttack(circleOnPlayer(Targeting.SNAPSHOT_PLAYER, 0.5, 0.0));
        world.startAttack(circleOnPlayer(Targeting.SNAPSHOT_PLAYER, 0.7, 0.0));

        assertEquals(2, world.getAttacks().size());

        run(0.8);

        assertEquals(GameConfig.PLAYER_MAX_HEALTH - 2.0 * DAMAGE, health(), DELTA);
    }

    private static AttackDefinition circleOnPlayer(final Targeting targeting,
                                                   final double    windup,
                                                   final double    lock)
    {
        return new AttackDefinition("Test", targeting,
                                    (origin, target, random) -> List.of(new CircleShape(target, 40.0)),
                                    DAMAGE, windup, lock, 0.0);
    }

    private double health()
    {
        return player.getHealth().getCurrent();
    }

    /* presses a key for exactly one update */
    private void press(final KeyCode key)
    {
        input.keyPressed(key);
        world.update(TICK, input);
        input.endTick();
        input.keyReleased(key);
    }

    private void run(final double seconds)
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
