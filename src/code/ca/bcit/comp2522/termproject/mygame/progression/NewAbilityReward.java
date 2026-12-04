package ca.bcit.comp2522.termproject.mygame.progression;

/**
 * A reward that adds a new ability to the run. The ability is owned but not
 * equipped: the player chooses whether to put it in a slot.
 *
 * @author Connor Whitesell
 * @version 1.0
 */
public class NewAbilityReward extends Reward
{
    private final Ability ability;

    /**
     * Builds the reward.
     *
     * @param abilityId the id of the ability to add
     * @throws IllegalArgumentException if abilityId is null or unknown
     */
    public NewAbilityReward(final String abilityId)
    {
        if(abilityId == null)
        {
            throw new IllegalArgumentException("The ability id must not be null");
        }

        this.ability = AbilityLibrary.create(abilityId);
    }

    @Override
    public String getTitle()
    {
        return ability.getName();
    }

    @Override
    public String getKind()
    {
        return "New ability · " + ability.getType() + " · " + ability.getCategory().getLabel();
    }

    @Override
    public String getDescription()
    {
        return ability.describe() + ability.describeCombo();
    }

    @Override
    public void applyTo(final RunState run)
    {
        run.addAbility(ability);
    }
}
