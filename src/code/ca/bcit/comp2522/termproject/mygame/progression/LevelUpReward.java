package ca.bcit.comp2522.termproject.mygame.progression;

/**
 * A reward that raises one of the run's abilities by one level.
 *
 * @author Connor Whitesell
 * @version 1.0
 */
public class LevelUpReward extends Reward
{
    private final Ability ability;

    /**
     * Builds the reward.
     *
     * @param ability an owned ability below its top level
     * @throws IllegalArgumentException if ability is null
     */
    public LevelUpReward(final Ability ability)
    {
        if(ability == null)
        {
            throw new IllegalArgumentException("The ability must not be null");
        }

        this.ability = ability;
    }

    @Override
    public String getTitle()
    {
        return ability.getDisplayName() + ": Level " + (ability.getLevel() + 1);
    }

    @Override
    public String getKind()
    {
        return "Level up";
    }

    @Override
    public String getDescription()
    {
        if(ability.getLevel() + 1 == Ability.MAX_LEVEL)
        {
            return "+25% power. At this level it can evolve.";
        }

        return "+25% power.";
    }

    @Override
    public void applyTo(final RunState run)
    {
        ability.levelUp();
    }
}
