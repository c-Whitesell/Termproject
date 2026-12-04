package ca.bcit.comp2522.termproject.mygame.progression;

import ca.bcit.comp2522.termproject.mygame.combat.GameWorld;
import ca.bcit.comp2522.termproject.mygame.combat.Player;

/**
 * Restores some of the player's health. Healing abilities are oGCDs.
 *
 * @author Connor Whitesell
 * @version 1.0
 */
public class HealAbility extends Ability
{
    private final double amount;

    /**
     * Builds a healing ability.
     *
     * @param id              a unique id
     * @param name            the full name
     * @param shortName       a short name for the hotbar
     * @param cooldownSeconds the ability's own cooldown
     * @param amount          health restored at level 1
     * @throws IllegalArgumentException if amount is not positive
     */
    public HealAbility(final String id,
                       final String name,
                       final String shortName,
                       final double cooldownSeconds,
                       final double amount)
    {
        super(id, name, shortName, AbilityType.OGCD, AbilityCategory.HEALING, cooldownSeconds);

        if(amount <= 0.0)
        {
            throw new IllegalArgumentException("The healing amount must be positive");
        }

        this.amount = amount;
    }

    @Override
    public void activate(final GameWorld world,
                         final Player    user)
    {
        world.healPlayer(amount * getPower());
    }

    @Override
    public String describe()
    {
        return String.format("Restores %d health.", Math.round(amount * getPower()));
    }
}
