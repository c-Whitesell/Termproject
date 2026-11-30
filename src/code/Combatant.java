/**
 * Anything in the arena that has health and a round hitbox and can be hurt:
 * the player and the bosses.
 *
 * @author Connor Whitesell
 * @version 1.0
 */
public abstract class Combatant
{
    private final Health health;
    private final double radius;
    private Vector2      position;

    /**
     * Builds a combatant at full health.
     *
     * @param position  where it starts
     * @param radius    the radius of its hitbox
     * @param maxHealth its maximum hit points
     * @throws IllegalArgumentException if position is null or a number is not positive
     */
    protected Combatant(final Vector2 position,
                        final double  radius,
                        final double  maxHealth)
    {
        if(position == null)
        {
            throw new IllegalArgumentException("The position must not be null");
        }

        if(radius <= 0.0)
        {
            throw new IllegalArgumentException("The radius must be positive");
        }

        this.position = position;
        this.radius   = radius;
        this.health   = new Health(maxHealth);
    }

    /**
     * Takes damage straight from health. Subclasses can override this to
     * apply shields, dodging or other defences first.
     *
     * @param amount the incoming damage
     * @return the hit points actually lost
     */
    public double takeDamage(final double amount)
    {
        return health.damage(amount);
    }

    /**
     * @return where the combatant is
     */
    public Vector2 getPosition()
    {
        return position;
    }

    /**
     * @return the centre of the hitbox; the same as the position unless a
     *         subclass says otherwise
     */
    public Vector2 getHitboxCenter()
    {
        return position;
    }

    /**
     * @return the radius of the hitbox
     */
    public double getRadius()
    {
        return radius;
    }

    /**
     * @return the combatant's health
     */
    public Health getHealth()
    {
        return health;
    }

    /**
     * @return true when no health is left
     */
    public boolean isDefeated()
    {
        return health.isDepleted();
    }

    /**
     * @param position the new position
     */
    protected void setPosition(final Vector2 position)
    {
        this.position = position;
    }
}
