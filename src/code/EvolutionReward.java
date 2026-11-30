/**
 * A reward that evolves one of the run's abilities into one of its
 * branches. The branches of an ability are offered side by side, so taking
 * one means giving up the other.
 *
 * @author Connor Whitesell
 * @version 1.0
 */
public class EvolutionReward extends Reward
{
    private final Ability   ability;
    private final Evolution evolution;

    /**
     * Builds the reward.
     *
     * @param ability   an owned ability that can evolve
     * @param evolution one of its evolution options
     */
    public EvolutionReward(final Ability   ability,
                           final Evolution evolution)
    {
        this.ability   = ability;
        this.evolution = evolution;
    }

    @Override
    public String getTitle()
    {
        return ability.getName() + ": " + evolution.getName();
    }

    @Override
    public String getKind()
    {
        return "Evolution";
    }

    @Override
    public String getDescription()
    {
        return evolution.getDescription();
    }

    @Override
    public void applyTo(final RunState run)
    {
        ability.evolve(evolution);
    }
}
