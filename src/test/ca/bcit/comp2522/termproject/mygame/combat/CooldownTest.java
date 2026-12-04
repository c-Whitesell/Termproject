package ca.bcit.comp2522.termproject.mygame.combat;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Checks the Cooldown and Health classes.
 *
 * @author Connor Whitesell
 * @version 1.0
 */
class CooldownTest
{
    private static final double DELTA = 1e-9;

    @Test
    void cooldownStartsReadyAndCountsDown()
    {
        final Cooldown cooldown;

        cooldown = new Cooldown(2.0);

        assertTrue(cooldown.isReady());

        cooldown.start();
        assertFalse(cooldown.isReady());
        assertEquals(1.0, cooldown.getFractionRemaining(), DELTA);

        cooldown.update(1.5);
        assertEquals(0.5, cooldown.getRemaining(), DELTA);

        cooldown.update(1.0);
        assertTrue(cooldown.isReady());
        assertEquals(0.0, cooldown.getRemaining(), DELTA);
    }

    @Test
    void cooldownCanStartAtAnotherLength()
    {
        final Cooldown cooldown;

        cooldown = new Cooldown(2.0);
        cooldown.start(0.5);

        assertEquals(0.5, cooldown.getRemaining(), DELTA);
    }

    @Test
    void healthNeverGoesBelowZeroOrAboveMaximum()
    {
        final Health health;

        health = new Health(100.0);

        assertEquals(30.0, health.damage(30.0), DELTA);
        assertEquals(70.0, health.getCurrent(), DELTA);

        assertEquals(30.0, health.heal(50.0), DELTA);
        assertEquals(100.0, health.getCurrent(), DELTA);

        assertEquals(100.0, health.damage(500.0), DELTA);
        assertTrue(health.isDepleted());
    }

    @Test
    void invalidValuesAreRejected()
    {
        assertThrows(IllegalArgumentException.class, () -> new Cooldown(-1.0));
        assertThrows(IllegalArgumentException.class, () -> new Health(0.0));
        assertThrows(IllegalArgumentException.class, () -> new Health(10.0).damage(-1.0));
    }
}
