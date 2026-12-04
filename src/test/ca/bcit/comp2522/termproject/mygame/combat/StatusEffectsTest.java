package ca.bcit.comp2522.termproject.mygame.combat;

import org.junit.jupiter.api.Test;

import ca.bcit.comp2522.termproject.mygame.engine.Vector2;
import ca.bcit.comp2522.termproject.mygame.progression.AbilityLibrary;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Checks status effect timing, strength, refreshing and expiry.
 *
 * @author Connor Whitesell
 * @version 1.0
 */
class StatusEffectsTest
{
    private static final double TICK  = 1.0 / 60.0;
    private static final double DELTA = 1e-9;

    private final StatusEffects effects = new StatusEffects();

    @Test
    void burnDealsItsDamageOncePerSecond()
    {
        effects.apply(new StatusEffect(StatusType.BURN, 5.0, 3.0));

        assertEquals(0.0, run(0.5), DELTA);
        assertEquals(5.0, run(0.5), DELTA);
        assertEquals(10.0, run(2.0), DELTA);
        assertFalse(effects.has(StatusType.BURN));
    }

    @Test
    void effectExpiresExactlyAtTheEndOfItsDuration()
    {
        effects.apply(new StatusEffect(StatusType.SLOW, 0.4, 2.0));

        run(1.95);
        assertTrue(effects.has(StatusType.SLOW));

        run(0.05);
        assertFalse(effects.has(StatusType.SLOW));
    }

    @Test
    void vulnerableIncreasesDamageTaken()
    {
        assertEquals(1.0, effects.getDamageTakenMultiplier(), DELTA);

        effects.apply(new StatusEffect(StatusType.VULNERABLE, 0.25, 5.0));

        assertEquals(1.25, effects.getDamageTakenMultiplier(), DELTA);
    }

    @Test
    void slowReducesSpeedButNeverStopsTheCombatant()
    {
        effects.apply(new StatusEffect(StatusType.SLOW, 0.4, 5.0));
        assertEquals(0.6, effects.getSpeedMultiplier(), DELTA);

        effects.apply(new StatusEffect(StatusType.SLOW, 5.0, 5.0));
        assertEquals(0.2, effects.getSpeedMultiplier(), DELTA);
    }

    @Test
    void applyingTheSameKindAgainRefreshesIt()
    {
        effects.apply(new StatusEffect(StatusType.SLOW, 0.4, 2.0));
        run(1.5);
        effects.apply(new StatusEffect(StatusType.SLOW, 0.4, 2.0));
        run(1.5);

        assertTrue(effects.has(StatusType.SLOW));
        assertEquals(1, effects.getAll().size());
    }

    @Test
    void freshCopyStartsFromTheBeginning()
    {
        final StatusEffect original;

        original = new StatusEffect(StatusType.BURN, 4.0, 4.0);
        original.update(3.0);

        assertEquals(4.0, original.freshCopy().getSecondsLeft(), DELTA);
    }

    @Test
    void vulnerablePlayerTakesMoreDamage()
    {
        final Player player;

        player = new Player(Vector2.ZERO, AbilityLibrary.createStarterBar());
        player.applyStatus(new StatusEffect(StatusType.VULNERABLE, 0.5, 5.0));

        assertEquals(30.0, player.takeDamage(20.0), DELTA);
    }

    @Test
    void invalidEffectsAreRejected()
    {
        assertThrows(IllegalArgumentException.class, () -> new StatusEffect(StatusType.BURN, 0.0, 1.0));
        assertThrows(IllegalArgumentException.class, () -> new StatusEffect(null, 1.0, 1.0));
    }

    private double run(final double seconds)
    {
        final int steps;
        double    damage;

        steps  = (int) Math.round(seconds / TICK);
        damage = 0.0;

        for(int i = 0; i < steps; i++)
        {
            damage += effects.update(TICK);
        }

        return damage;
    }
}
