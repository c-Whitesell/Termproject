package ca.bcit.comp2522.termproject.mygame.progression;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

/**
 * Picks the reward choices offered after a boss.
 *
 * If an owned ability is ready to evolve, both of its branches are always
 * offered together, so evolving is a real choice between two directions.
 * The other choices are drawn at random from everything the run could still
 * use: unlocked abilities it does not own yet, level-ups, and passives
 * (synergy passives only if not already taken, and only once the run has
 * any passive they build on).
 *
 * @author Connor Whitesell
 * @version 1.0
 */
public final class RewardGenerator
{
    private RewardGenerator()
    {
    }

    /**
     * Builds a set of reward choices.
     *
     * @param run    the current run
     * @param random the source of randomness
     * @param count  how many choices to offer
     * @return up to count different rewards
     */
    public static List<Reward> generate(final RunState run,
                                        final Random   random,
                                        final int      count)
    {
        final List<Reward>  chosen;
        final List<Reward>  others;
        final List<Ability> evolvable;

        chosen    = new ArrayList<>();
        others    = new ArrayList<>();
        evolvable = run.getOwnedAbilities()
                       .stream()
                       .filter(Ability::canEvolve)
                       .collect(Collectors.toList());

        if(!evolvable.isEmpty() && count >= 2)
        {
            final Ability ability;

            ability = evolvable.get(random.nextInt(evolvable.size()));

            for(final Evolution evolution : ability.getEvolutionOptions())
            {
                chosen.add(new EvolutionReward(ability, evolution));
            }
        }

        addNewAbilities(run, others);
        addLevelUps(run, others);
        addPassives(run, others);

        Collections.shuffle(others, random);

        for(final Reward reward : others)
        {
            if(chosen.size() >= count)
            {
                break;
            }

            chosen.add(reward);
        }

        return chosen;
    }

    private static void addNewAbilities(final RunState     run,
                                        final List<Reward> rewards)
    {
        for(final String id : run.getAvailableAbilityIds())
        {
            if(!run.owns(id))
            {
                rewards.add(new NewAbilityReward(id));
            }
        }
    }

    private static void addLevelUps(final RunState     run,
                                    final List<Reward> rewards)
    {
        for(final Ability ability : run.getOwnedAbilities())
        {
            if(ability.canLevelUp())
            {
                rewards.add(new LevelUpReward(ability));
            }
        }
    }

    private static void addPassives(final RunState     run,
                                    final List<Reward> rewards)
    {
        PassiveLibrary.getAll()
                      .stream()
                      .filter(passive -> !passive.isUnique() || !run.hasPassive(passive.getId()))
                      .filter(passive -> passive.isAvailableTo(run))
                      .map(PassiveReward::new)
                      .forEach(rewards::add);
    }
}
