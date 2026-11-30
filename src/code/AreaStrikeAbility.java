import java.util.List;

/**
 * Instantly hits an area in front of the player (a cone, a line...). The
 * area is built from the player's position and aim by a ShapeFactory, using
 * the same shapes as boss telegraphs.
 *
 * @author Connor Whitesell
 * @version 1.0
 */
public class AreaStrikeAbility extends Ability
{
    private final double       damage;
    private final ShapeFactory area;

    /**
     * Builds an area strike.
     *
     * @param name            the full name
     * @param shortName       a short name for the hotbar
     * @param type            GCD or oGCD
     * @param cooldownSeconds the ability's own cooldown (0 for GCD abilities)
     * @param damage          damage if the boss is in the area
     * @param area            builds the area from the player's position
     *                        (origin) and a point in the aim direction (target)
     * @throws IllegalArgumentException if damage is negative or area is null
     */
    public AreaStrikeAbility(final String       name,
                             final String       shortName,
                             final AbilityType  type,
                             final double       cooldownSeconds,
                             final double       damage,
                             final ShapeFactory area)
    {
        super(name, shortName, type, cooldownSeconds);

        if(damage < 0.0 || area == null)
        {
            throw new IllegalArgumentException("Damage must not be negative and area must not be null");
        }

        this.damage = damage;
        this.area   = area;
    }

    @Override
    public void activate(final GameWorld world,
                         final Player    user)
    {
        final Vector2           origin;
        final List<AttackShape> shapes;

        origin = user.getPosition();
        shapes = area.create(origin, origin.add(user.getAimDirection()), world.getRandom());

        world.strikeBoss(shapes, damage);
    }
}
