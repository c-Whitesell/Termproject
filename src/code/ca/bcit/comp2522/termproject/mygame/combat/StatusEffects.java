package ca.bcit.comp2522.termproject.mygame.combat;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * The status effects currently on one combatant. There is at most one effect
 * of each kind: applying a kind that is already there replaces it, which
 * refreshes its duration.
 *
 * @author Connor Whitesell
 * @version 1.0
 */
public class StatusEffects
{
    /* a slow can never take away more than this share of speed */
    private static final double MAX_SLOW = 0.8;

    private final Map<StatusType, StatusEffect> effects;

    /**
     * Starts with no effects.
     */
    public StatusEffects()
    {
        effects = new EnumMap<>(StatusType.class);
    }

    /**
     * Applies an effect, replacing any effect of the same kind.
     *
     * @param effect the effect to apply
     */
    public void apply(final StatusEffect effect)
    {
        effects.put(effect.getType(), effect);
    }

    /**
     * Ages every effect and removes the ones that have run out.
     *
     * @param seconds the time that has passed
     * @return the total damage the effects deal during this time
     */
    public double update(final double seconds)
    {
        double damage;

        damage = 0.0;

        for(final StatusEffect effect : effects.values())
        {
            damage += effect.update(seconds);
        }

        effects.values().removeIf(StatusEffect::isExpired);

        return damage;
    }

    /**
     * Removes every effect.
     */
    public void clear()
    {
        effects.clear();
    }

    /**
     * @param type a kind of effect
     * @return true if an effect of that kind is active
     */
    public boolean has(final StatusType type)
    {
        return effects.containsKey(type);
    }

    /**
     * @param type a kind of effect
     * @return the strength of that effect, or 0 if it is not active
     */
    public double getStrength(final StatusType type)
    {
        if(has(type))
        {
            return effects.get(type).getStrength();
        }

        return 0.0;
    }

    /**
     * @return what incoming damage is multiplied by: 1.0 normally, more
     *         while vulnerable
     */
    public double getDamageTakenMultiplier()
    {
        if(has(StatusType.VULNERABLE))
        {
            return 1.0 + effects.get(StatusType.VULNERABLE).getStrength();
        }

        return 1.0;
    }

    /**
     * @return what movement speed is multiplied by: 1.0 normally, less while slowed
     */
    public double getSpeedMultiplier()
    {
        if(has(StatusType.SLOW))
        {
            return 1.0 - Math.min(MAX_SLOW, effects.get(StatusType.SLOW).getStrength());
        }

        return 1.0;
    }

    /**
     * @return the active effects, in the order of StatusType, as a new list
     */
    public List<StatusEffect> getAll()
    {
        return new ArrayList<>(effects.values());
    }
}
