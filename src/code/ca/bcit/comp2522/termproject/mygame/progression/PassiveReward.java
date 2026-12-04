package ca.bcit.comp2522.termproject.mygame.progression;

/**
 * A reward that gives the run a passive upgrade.
 *
 * @author Connor Whitesell
 * @version 1.0
 */
public class PassiveReward extends Reward
{
    private final Passive passive;

    /**
     * Builds the reward.
     *
     * @param passive the passive to give
     * @throws IllegalArgumentException if passive is null
     */
    public PassiveReward(final Passive passive)
    {
        if(passive == null)
        {
            throw new IllegalArgumentException("The passive must not be null");
        }

        this.passive = passive;
    }

    @Override
    public String getTitle()
    {
        return passive.getName();
    }

    @Override
    public String getKind()
    {
        if(passive.isUnique())
        {
            return "Passive · Synergy";
        }

        return "Passive";
    }

    @Override
    public String getDescription()
    {
        return passive.getDescription();
    }

    @Override
    public void applyTo(final RunState run)
    {
        run.addPassive(passive);
    }
}
