package ca.bcit.comp2522.termproject.mygame.progression;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ca.bcit.comp2522.termproject.mygame.combat.GameWorld;
import ca.bcit.comp2522.termproject.mygame.combat.Player;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Checks the GCD and oGCD rules of the ability bar, and GCD queueing.
 *
 * @author Connor Whitesell
 * @version 1.0
 */
class AbilityBarTest
{
    private static final double GCD           = 1.2;
    private static final double QUEUE_WINDOW  = 0.3;
    private static final double OGCD_COOLDOWN = 10.0;

    private AbilityBar      bar;
    private CountingAbility gcdOne;
    private CountingAbility gcdTwo;
    private CountingAbility ogcd;

    @BeforeEach
    void setUp()
    {
        bar    = new AbilityBar(GCD, QUEUE_WINDOW);
        gcdOne = new CountingAbility(AbilityType.GCD, 0.0);
        gcdTwo = new CountingAbility(AbilityType.GCD, 0.0);
        ogcd   = new CountingAbility(AbilityType.OGCD, OGCD_COOLDOWN);

        bar.equip(0, gcdOne);
        bar.equip(1, gcdTwo);
        bar.equip(2, ogcd);
    }

    @Test
    void gcdAbilitiesShareOneCooldown()
    {
        assertTrue(bar.tryActivate(0, null, null));
        /* the other GCD ability is blocked by the shared GCD */
        assertFalse(bar.tryActivate(1, null, null));

        update(GCD);

        assertTrue(bar.tryActivate(1, null, null));
        assertEquals(1, gcdOne.uses);
        assertEquals(1, gcdTwo.uses);
    }

    @Test
    void ogcdIgnoresTheGcdButHasItsOwnCooldown()
    {
        bar.tryActivate(0, null, null);

        /* usable straight after a GCD ability */
        assertTrue(bar.tryActivate(2, null, null));
        /* but not again until its own cooldown is over */
        update(GCD);
        assertFalse(bar.tryActivate(2, null, null));

        update(OGCD_COOLDOWN);
        assertTrue(bar.tryActivate(2, null, null));
        assertEquals(2, ogcd.uses);
    }

    @Test
    void ogcdDoesNotStartTheGcd()
    {
        bar.tryActivate(2, null, null);

        assertTrue(bar.getGlobalCooldown().isReady());
    }

    @Test
    void earlyPressIsQueuedAndFiresWhenTheGcdEnds()
    {
        bar.tryActivate(0, null, null);
        update(GCD - 0.2);

        /* 0.2 s early: inside the queue window */
        assertFalse(bar.tryActivate(1, null, null));
        assertEquals(0, gcdTwo.uses);

        update(0.2);

        assertEquals(1, gcdTwo.uses);
        assertFalse(bar.getGlobalCooldown().isReady());
    }

    @Test
    void tooEarlyPressIsNotQueued()
    {
        bar.tryActivate(0, null, null);
        update(0.1);

        bar.tryActivate(1, null, null);
        update(GCD);

        assertEquals(0, gcdTwo.uses);
    }

    @Test
    void emptySlotDoesNothing()
    {
        assertFalse(bar.tryActivate(5, null, null));
        assertTrue(bar.getGlobalCooldown().isReady());
    }

    @Test
    void invalidSlotIsRejected()
    {
        assertThrows(IllegalArgumentException.class, () -> bar.tryActivate(6, null, null));
    }

    /* runs the bar's updates in 1/60 s steps, as the game does */
    private void update(final double seconds)
    {
        final int steps;

        steps = (int) Math.round(seconds * 60.0);

        for(int i = 0; i < steps; i++)
        {
            bar.update(1.0 / 60.0, null, null);
        }
    }

    /* an ability that only counts how often it is used */
    private static class CountingAbility extends Ability
    {
        private int uses;

        CountingAbility(final AbilityType type,
                        final double      cooldownSeconds)
        {
            super("test", "Test", "Test", type, AbilityCategory.DAMAGE, cooldownSeconds);
            uses = 0;
        }

        @Override
        public void activate(final GameWorld world,
                             final Player    user)
        {
            uses++;
        }

        @Override
        public String describe()
        {
            return "Counts its uses.";
        }
    }
}
