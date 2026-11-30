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
     * @param name            the full name
     * @param shortName       a short name for the hotbar
     * @param cooldownSeconds the ability's own cooldown
     * @param amount          how much damage the shield can absorb
     * @param durationSeconds how long the shield lasts
     * @throws IllegalArgumentException if amount or duration is not positive
     */
    public ShieldAbility(final String name,
                         final String shortName,
                         final double cooldownSeconds,
                         final double amount,
                         final double durationSeconds)
    {
        super(name, shortName, AbilityType.OGCD, cooldownSeconds);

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
        user.addShield(amount, durationSeconds);
    }
}
