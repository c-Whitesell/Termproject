package ca.bcit.comp2522.termproject.mygame.progression;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ca.bcit.comp2522.termproject.mygame.combat.GameWorld;
import ca.bcit.comp2522.termproject.mygame.combat.Player;
import ca.bcit.comp2522.termproject.mygame.engine.GameConfig;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Checks GCD combos: the bonus only applies in the right order, within the
 * combo window, and is never left switched on.
 *
 * @author Connor Whitesell
 * @version 1.0
 */
class ComboTest
{
    private static final double GCD   = 1.2;
    private static final double BONUS = 1.5;
    private static final double DELTA = 1e-9;

    private AbilityBar    bar;
    private PowerRecorder opener;
    private PowerRecorder follower;
    private PowerRecorder other;

    @BeforeEach
    void setUp()
    {
        bar      = new AbilityBar(GCD, 0.3);
        opener   = new PowerRecorder("opener");
        follower = new PowerRecorder("follower");
        other    = new PowerRecorder("other");

        follower.setCombo("opener", "Opener", BONUS);

        bar.equip(0, opener);
        bar.equip(1, follower);
        bar.equip(2, other);
    }

    @Test
    void followerIsStrongerRightAfterTheOpener()
    {
        bar.tryActivate(0, null, null);
        wait(GCD);

        assertTrue(bar.isNextInCombo(follower));
        bar.tryActivate(1, null, null);

        assertEquals(BONUS, follower.lastPower, DELTA);
        assertEquals(2, bar.getComboStep());
    }

    @Test
    void followerOnItsOwnGetsNoBonus()
    {
        bar.tryActivate(1, null, null);

        assertEquals(1.0, follower.lastPower, DELTA);
        assertEquals(1, bar.getComboStep());
    }

    @Test
    void anotherGcdInBetweenBreaksTheCombo()
    {
        bar.tryActivate(0, null, null);
        wait(GCD);
        bar.tryActivate(2, null, null);
        wait(GCD);

        assertFalse(bar.isNextInCombo(follower));
        bar.tryActivate(1, null, null);

        assertEquals(1.0, follower.lastPower, DELTA);
    }

    @Test
    void waitingTooLongBreaksTheCombo()
    {
        bar.tryActivate(0, null, null);
        wait(GameConfig.COMBO_WINDOW_SECONDS + 0.5);

        assertEquals(0, bar.getComboStep());
        bar.tryActivate(1, null, null);

        assertEquals(1.0, follower.lastPower, DELTA);
    }

    @Test
    void bonusIsSwitchedOffAfterTheComboStep()
    {
        bar.tryActivate(0, null, null);
        wait(GCD);
        bar.tryActivate(1, null, null);

        assertEquals(1.0, follower.getPower(), DELTA);
    }

    @Test
    void newFightStartsWithNoCombo()
    {
        bar.tryActivate(0, null, null);
        bar.resetCooldowns();

        assertFalse(bar.isNextInCombo(follower));
        assertEquals(0, bar.getComboStep());
    }

    @Test
    void starterKitHasTheBoltLanceCleaveCombo()
    {
        final Ability lance;
        final Ability cleave;

        lance  = AbilityLibrary.create(AbilityLibrary.LANCE);
        cleave = AbilityLibrary.create(AbilityLibrary.CLEAVE);

        assertEquals(AbilityLibrary.BOLT, lance.getComboPreviousId());
        assertEquals(AbilityLibrary.LANCE, cleave.getComboPreviousId());
        assertTrue(cleave.describeCombo().contains("after Piercing Lance"));
    }

    private void wait(final double seconds)
    {
        final int steps;

        steps = (int) Math.round(seconds * 60.0);

        for(int i = 0; i < steps; i++)
        {
            bar.update(1.0 / 60.0, null, null);
        }
    }

    /* a GCD ability that remembers how strong it was when last used */
    private static class PowerRecorder extends Ability
    {
        private double lastPower;

        PowerRecorder(final String id)
        {
            super(id, id, id, AbilityType.GCD, AbilityCategory.DAMAGE, 0.0);
            lastPower = 0.0;
        }

        @Override
        public void activate(final GameWorld world,
                             final Player    user)
        {
            lastPower = getPower();
        }

        @Override
        public String describe()
        {
            return "Records its power.";
        }
    }
}
