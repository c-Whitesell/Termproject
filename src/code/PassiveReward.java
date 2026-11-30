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
     */
    public PassiveReward(final Passive passive)
    {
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
