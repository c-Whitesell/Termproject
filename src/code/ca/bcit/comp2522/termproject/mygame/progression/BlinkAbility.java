package ca.bcit.comp2522.termproject.mygame.progression;

import ca.bcit.comp2522.termproject.mygame.combat.GameWorld;
import ca.bcit.comp2522.termproject.mygame.combat.Player;

/**
 * Teleports the player a short distance towards the mouse, with a moment of
 * invulnerability. Blinking abilities are oGCDs, separate from the dodge.
 *
 * @author Connor Whitesell
 * @version 1.0
 */
public class BlinkAbility extends Ability
{
    private static final double INVULNERABLE_SECONDS = 0.25;

    private final double distance;

    /**
     * Builds a blink ability.
     *
     * @param id              a unique id
     * @param name            the full name
     * @param shortName       a short name for the hotbar
     * @param cooldownSeconds the ability's own cooldown
     * @param distance        how far the player teleports
     * @throws IllegalArgumentException if distance is not positive
     */
    public BlinkAbility(final String id,
                        final String name,
                        final String shortName,
                        final double cooldownSeconds,
                        final double distance)
    {
        super(id, name, shortName, AbilityType.OGCD, AbilityCategory.MOBILITY, cooldownSeconds);

        if(distance <= 0.0)
        {
            throw new IllegalArgumentException("The blink distance must be positive");
        }

        this.distance = distance;
    }

    @Override
    public void activate(final GameWorld world,
                         final Player    user)
    {
        user.blink(distance, INVULNERABLE_SECONDS, world);
    }

    @Override
    public String describe()
    {
        return String.format("Teleports %d units towards the mouse, briefly invulnerable.",
                             Math.round(distance));
    }
}
