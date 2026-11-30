/**
 * Something the player can do from an ability slot.
 *
 * Each subclass decides what the ability does in activate(). The cooldown
 * rules are not handled here but by AbilityBar, so every ability follows the
 * same GCD and oGCD rules.
 *
 * @author Connor Whitesell
 * @version 1.0
 */
public abstract class Ability
{
    private final String      name;
    private final String      shortName;
    private final AbilityType type;
    private final Cooldown    cooldown;

    /**
     * Builds an ability.
     *
     * @param name            the full name
     * @param shortName       a short name that fits on a hotbar slot
     * @param type            GCD or oGCD
     * @param cooldownSeconds the ability's own cooldown; GCD abilities use the
     *                        shared GCD instead, so pass 0 for them
     * @throws IllegalArgumentException if a value is null or cooldownSeconds is negative
     */
    protected Ability(final String      name,
                      final String      shortName,
                      final AbilityType type,
                      final double      cooldownSeconds)
    {
        if(name == null || shortName == null || type == null)
        {
            throw new IllegalArgumentException("The names and type must not be null");
        }

        this.name      = name;
        this.shortName = shortName;
        this.type      = type;
        this.cooldown  = new Cooldown(cooldownSeconds);
    }

    /**
     * Does what the ability does. Only called by AbilityBar, once it has
     * checked the cooldowns.
     *
     * @param world the current encounter
     * @param user  the player using the ability
     */
    public abstract void activate(final GameWorld world,
                                  final Player    user);

    /**
     * @return the full name
     */
    public String getName()
    {
        return name;
    }

    /**
     * @return the short name for the hotbar
     */
    public String getShortName()
    {
        return shortName;
    }

    /**
     * @return GCD or oGCD
     */
    public AbilityType getType()
    {
        return type;
    }

    /**
     * @return the ability's own cooldown (always ready for GCD abilities)
     */
    public Cooldown getCooldown()
    {
        return cooldown;
    }
}
