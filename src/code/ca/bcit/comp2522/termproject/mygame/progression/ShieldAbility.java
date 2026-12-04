package ca.bcit.comp2522.termproject.mygame.progression;

import ca.bcit.comp2522.termproject.mygame.combat.GameWorld;
import ca.bcit.comp2522.termproject.mygame.combat.Player;

/**
 * Gives the player a shield that soaks up damage before health does, for a
 * limited time.
 *
 * @author Connor Whitesell
 * @version 1.0
 */
public class ShieldAbility extends Ability
{
    private final double amount;
    private final double durationSeconds;

    /**
     * Builds a shield ability. Shields are defensive oGCDs.
     *
     * @param id              a unique id
     * @param name            the full name
     * @param shortName       a short name for the hotbar
     * @param cooldownSeconds the ability's own cooldown
     * @param amount          how much damage the shield absorbs at level 1
     * @param durationSeconds how long the shield lasts
     * @throws IllegalArgumentException if amount or duration is not positive
     */
    public ShieldAbility(final String id,
                         final String name,
                         final String shortName,
                         final double cooldownSeconds,
                         final double amount,
                         final double durationSeconds)
    {
        super(id, name, shortName, AbilityType.OGCD, AbilityCategory.DEFENSE, cooldownSeconds);

        if(amount <= 0.0 || durationSeconds <= 0.0)
        {
            throw new IllegalArgumentException("The shield amount and duration must be positive");
        }

        this.amount          = amount;
        this.durationSeconds = durationSeconds;
    }

    @Override
    public void activate(final GameWorld world,
                         final Player    user)
    {
        user.addShield(amount * getPower(), durationSeconds);
    }

    @Override
    public String describe()
    {
        return String.format("Shield that absorbs %d damage for %.0f seconds.",
                             Math.round(amount * getPower()), durationSeconds);
    }
}
