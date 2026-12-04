package ca.bcit.comp2522.termproject.mygame.progression;

import java.util.List;
import java.util.Random;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Checks which rewards are offered after a boss.
 *
 * @author Connor Whitesell
 * @version 1.0
 */
class RewardGeneratorTest
{
    private static final int TRIES = 200;

    @Test
    void offersTheRequestedNumberOfChoices()
    {
        final RunState run;

        run = new RunState(UnlockCatalog.getDefaultUnlocks(), 2);

        assertEquals(3, RewardGenerator.generate(run, new Random(1), 3).size());
    }

    @Test
    void bothEvolutionBranchesAreOfferedTogether()
    {
        final RunState     run;
        final Ability      bolt;
        final List<Reward> rewards;

        run  = new RunState(UnlockCatalog.getDefaultUnlocks(), 2);
        bolt = run.getLoadout().getAbility(0);
        bolt.levelUp();
        bolt.levelUp();

        rewards = RewardGenerator.generate(run, new Random(1), 3);

        assertTrue(rewards.get(0) instanceof EvolutionReward);
        assertTrue(rewards.get(1) instanceof EvolutionReward);
        assertFalse(rewards.get(2) instanceof EvolutionReward);
    }

    @Test
    void lockedAbilitiesAreNeverOffered()
    {
        final RunState run;
        final Random   random;

        run    = new RunState(UnlockCatalog.getDefaultUnlocks(), 2);
        random = new Random(7);

        for(int i = 0; i < TRIES; i++)
        {
            for(final Reward reward : RewardGenerator.generate(run, random, 3))
            {
                assertFalse(reward.getTitle().equals("Shatter") || reward.getTitle().equals("Phase Step"));
            }
        }
    }

    @Test
    void synergyPassiveIsNotOfferedTwice()
    {
        final RunState run;
        final Random   random;

        run    = new RunState(UnlockCatalog.getDefaultUnlocks(), 2);
        random = new Random(3);

        for(final Passive passive : PassiveLibrary.getAll())
        {
            if(passive.isUnique())
            {
                run.addPassive(passive);
            }
        }

        for(int i = 0; i < TRIES; i++)
        {
            for(final Reward reward : RewardGenerator.generate(run, random, 3))
            {
                assertFalse(reward.getTitle().equals("Kindling") || reward.getTitle().equals("Momentum"));
            }
        }
    }

    @Test
    void choosingANewAbilityAddsItToTheRun()
    {
        final RunState run;
        final Reward   reward;

        run    = new RunState(UnlockCatalog.getDefaultUnlocks(), 2);
        reward = new NewAbilityReward(AbilityLibrary.SECOND_WIND);
        reward.applyTo(run);

        assertTrue(run.owns(AbilityLibrary.SECOND_WIND));
    }
}
