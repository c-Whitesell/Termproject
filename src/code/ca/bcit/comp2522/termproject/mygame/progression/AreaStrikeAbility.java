package ca.bcit.comp2522.termproject.mygame.progression;

import java.util.List;

import ca.bcit.comp2522.termproject.mygame.attacks.AttackShape;
import ca.bcit.comp2522.termproject.mygame.attacks.ShapeFactory;
import ca.bcit.comp2522.termproject.mygame.combat.GameWorld;
import ca.bcit.comp2522.termproject.mygame.combat.Player;
import ca.bcit.comp2522.termproject.mygame.engine.Vector2;

/**
 * Instantly hits an area (a cone, a line, a circle...). The area is built
 * from the player's position and aim by a ShapeFactory, using the same
 * shapes as boss telegraphs.
 *
 * @author Connor Whitesell
 * @version 1.0
 */
public class AreaStrikeAbility extends Ability
{
    private final double       damage;
    private final ShapeFactory area;
    private final String       areaDescription;

    /**
     * Builds an area strike.
     *
     * @param id              a unique id
     * @param name            the full name
     * @param shortName       a short name for the hotbar
     * @param type            GCD or oGCD
     * @param category        the ability's main purpose
     * @param cooldownSeconds the ability's own cooldown (0 for GCD abilities)
     * @param damage          damage at level 1 if the boss is in the area
     * @param area            builds the area from the player's position
     *                        (origin) and a point in the aim direction (target)
     * @param areaDescription the area in words, e.g. "a wide cone in front of you"
     * @throws IllegalArgumentException if damage is negative or a value is null
     */
    public AreaStrikeAbility(final String          id,
                             final String          name,
                             final String          shortName,
                             final AbilityType     type,
                             final AbilityCategory category,
                             final double          cooldownSeconds,
                             final double          damage,
                             final ShapeFactory    area,
                             final String          areaDescription)
    {
        super(id, name, shortName, type, category, cooldownSeconds);

        if(damage < 0.0 || area == null || areaDescription == null)
        {
            throw new IllegalArgumentException("Damage must not be negative and area must not be null");
        }

        this.damage          = damage;
        this.area            = area;
        this.areaDescription = areaDescription;
    }

    @Override
    public void activate(final GameWorld world,
                         final Player    user)
    {
        final Vector2           origin;
        final List<AttackShape> shapes;

        origin = user.getPosition();
        shapes = area.create(origin, origin.add(user.getAimDirection()), world.getRandom());

        world.strikeBoss(shapes, getDamage(), this);
    }

    @Override
    public String describe()
    {
        return String.format("Hits %s for %d damage.", areaDescription, Math.round(getDamage()));
    }

    /**
     * @return the damage at the current level
     */
    public double getDamage()
    {
        return damage * getPower();
    }
}
