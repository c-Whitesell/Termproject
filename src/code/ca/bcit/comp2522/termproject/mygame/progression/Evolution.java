package ca.bcit.comp2522.termproject.mygame.progression;

import ca.bcit.comp2522.termproject.mygame.combat.StatusEffect;

/**
 * One branch an ability can evolve into once it reaches its top level. An
 * evolution changes how the ability behaves, not just its numbers: extra
 * projectiles, status effects on hit, healing, shorter cooldowns...
 *
 * Evolutions are immutable. They are built by starting from a name and
 * description and adding changes one at a time, each "with" method returning
 * a new copy, e.g.
 * <pre>
 * new Evolution("Overcharge", "Hits much harder.").withPower(1.6).withCritChance(0.15)
 * </pre>
 *
 * @author Connor Whitesell
 * @version 1.0
 */
public final class Evolution
{
    private final String       name;
    private final String       description;
    private final double       power;
    private final int          extraProjectiles;
    private final double       critChanceBonus;
    private final StatusEffect onHitEffect;
    private final double       cooldownMultiplier;
    private final double       healOnUse;
    private final double       healOnHit;

    /**
     * Builds an evolution that changes nothing yet.
     *
     * @param name        the evolution's name
     * @param description what it does, shown on reward cards
     * @throws IllegalArgumentException if a value is null
     */
    public Evolution(final String name,
                     final String description)
    {
        this(name, description, 1.0, 0, 0.0, null, 1.0, 0.0, 0.0);

        if(name == null || description == null)
        {
            throw new IllegalArgumentException("An evolution needs a name and a description");
        }
    }

    private Evolution(final String       name,
                      final String       description,
                      final double       power,
                      final int          extraProjectiles,
                      final double       critChanceBonus,
                      final StatusEffect onHitEffect,
                      final double       cooldownMultiplier,
                      final double       healOnUse,
                      final double       healOnHit)
    {
        this.name               = name;
        this.description        = description;
        this.power              = power;
        this.extraProjectiles   = extraProjectiles;
        this.critChanceBonus    = critChanceBonus;
        this.onHitEffect        = onHitEffect;
        this.cooldownMultiplier = cooldownMultiplier;
        this.healOnUse          = healOnUse;
        this.healOnHit          = healOnHit;
    }

    /**
     * @param multiplier what the ability's damage (or shield, or healing) is multiplied by
     * @return a copy with this change
     */
    public Evolution withPower(final double multiplier)
    {
        return new Evolution(name, description, multiplier, extraProjectiles, critChanceBonus,
                             onHitEffect, cooldownMultiplier, healOnUse, healOnHit);
    }

    /**
     * @param count projectiles fired on top of the ability's usual number
     * @return a copy with this change
     */
    public Evolution withExtraProjectiles(final int count)
    {
        return new Evolution(name, description, power, count, critChanceBonus,
                             onHitEffect, cooldownMultiplier, healOnUse, healOnHit);
    }

    /**
     * @param bonus added to the chance that the ability's hits are critical
     * @return a copy with this change
     */
    public Evolution withCritChance(final double bonus)
    {
        return new Evolution(name, description, power, extraProjectiles, bonus,
                             onHitEffect, cooldownMultiplier, healOnUse, healOnHit);
    }

    /**
     * @param effect the status effect the ability's hits apply to the boss
     * @return a copy with this change
     */
    public Evolution withOnHitEffect(final StatusEffect effect)
    {
        return new Evolution(name, description, power, extraProjectiles, critChanceBonus,
                             effect, cooldownMultiplier, healOnUse, healOnHit);
    }

    /**
     * @param multiplier what the ability's own cooldown is multiplied by
     * @return a copy with this change
     */
    public Evolution withCooldown(final double multiplier)
    {
        return new Evolution(name, description, power, extraProjectiles, critChanceBonus,
                             onHitEffect, multiplier, healOnUse, healOnHit);
    }

    /**
     * @param amount health restored each time the ability is used
     * @return a copy with this change
     */
    public Evolution withHealOnUse(final double amount)
    {
        return new Evolution(name, description, power, extraProjectiles, critChanceBonus,
                             onHitEffect, cooldownMultiplier, amount, healOnHit);
    }

    /**
     * @param amount health restored each time the ability hits the boss
     * @return a copy with this change
     */
    public Evolution withHealOnHit(final double amount)
    {
        return new Evolution(name, description, power, extraProjectiles, critChanceBonus,
                             onHitEffect, cooldownMultiplier, healOnUse, amount);
    }

    /**
     * @return the evolution's name
     */
    public String getName()
    {
        return name;
    }

    /**
     * @return what the evolution does
     */
    public String getDescription()
    {
        return description;
    }

    /**
     * @return the power multiplier
     */
    public double getPower()
    {
        return power;
    }

    /**
     * @return the extra projectiles
     */
    public int getExtraProjectiles()
    {
        return extraProjectiles;
    }

    /**
     * @return the extra critical chance
     */
    public double getCritChanceBonus()
    {
        return critChanceBonus;
    }

    /**
     * @return the status effect applied on hit, or null
     */
    public StatusEffect getOnHitEffect()
    {
        return onHitEffect;
    }

    /**
     * @return the cooldown multiplier
     */
    public double getCooldownMultiplier()
    {
        return cooldownMultiplier;
    }

    /**
     * @return the healing on use
     */
    public double getHealOnUse()
    {
        return healOnUse;
    }

    /**
     * @return the healing on hit
     */
    public double getHealOnHit()
    {
        return healOnHit;
    }
}
