package ca.bcit.comp2522.termproject.mygame.combat;

import ca.bcit.comp2522.termproject.mygame.engine.Vector2;
import ca.bcit.comp2522.termproject.mygame.progression.Ability;

/**
 * A shot fired by the player that flies in a straight line and damages the
 * boss on contact.
 *
 * @author Connor Whitesell
 * @version 1.0
 */
public class Projectile
{
    private final Vector2 velocity;
    private final double  radius;
    private final double  damage;
    private final Ability source;
    private final int     chainDepth;
    private Vector2       position;
    private double        secondsLeft;

    /**
     * Builds a projectile fired directly by an ability (chain depth 0).
     *
     * @param position    where it starts
     * @param velocity    its speed and direction, in virtual pixels per second
     * @param radius      the radius of its body
     * @param damage      the damage it does on contact
     * @param lifeSeconds how long it flies before disappearing
     * @param source      the ability that fired it (for critical hits and on-hit effects)
     */
    public Projectile(final Vector2 position,
                      final Vector2 velocity,
                      final double  radius,
                      final double  damage,
                      final double  lifeSeconds,
                      final Ability source)
    {
        this(position, velocity, radius, damage, lifeSeconds, source, 0);
    }

    /**
     * Builds a projectile, possibly set off by a trigger.
     *
     * @param position    where it starts
     * @param velocity    its speed and direction, in virtual pixels per second
     * @param radius      the radius of its body
     * @param damage      the damage it does on contact
     * @param lifeSeconds how long it flies before disappearing
     * @param source      the ability that fired it, or null for a bonus
     *                    projectile set off by a trigger
     * @param chainDepth  how many triggers led to this projectile (0 if an
     *                    ability fired it directly)
     * @throws IllegalArgumentException if position or velocity is null, the size or life is not
     *                                  positive, or the damage or chain depth is negative
     */
    public Projectile(final Vector2 position,
                      final Vector2 velocity,
                      final double  radius,
                      final double  damage,
                      final double  lifeSeconds,
                      final Ability source,
                      final int     chainDepth)
    {
        if(position == null || velocity == null)
        {
            throw new IllegalArgumentException("The position and velocity must not be null");
        }

        if(radius <= 0.0 || damage < 0.0 || lifeSeconds <= 0.0 || chainDepth < 0)
        {
            throw new IllegalArgumentException("The size and life must be positive, and the damage " +
                                               "and chain depth must not be negative");
        }

        this.position    = position;
        this.velocity    = velocity;
        this.radius      = radius;
        this.damage      = damage;
        this.secondsLeft = lifeSeconds;
        this.source      = source;
        this.chainDepth  = chainDepth;
    }

    /**
     * @return how many triggers led to this projectile
     */
    public int getChainDepth()
    {
        return chainDepth;
    }

    /**
     * Moves the projectile.
     *
     * @param seconds the time that has passed
     */
    public void update(final double seconds)
    {
        position     = position.add(velocity.multiply(seconds));
        secondsLeft -= seconds;
    }

    /**
     * @param target the combatant to check
     * @return true if the projectile is touching the target's hitbox
     */
    public boolean touches(final Combatant target)
    {
        return position.distanceTo(target.getHitboxCenter()) < radius + target.getRadius();
    }

    /**
     * @return true when the projectile has flown for its whole life
     */
    public boolean isExpired()
    {
        return secondsLeft <= 0.0;
    }

    /**
     * @return where the projectile is
     */
    public Vector2 getPosition()
    {
        return position;
    }

    /**
     * @return the radius of its body
     */
    public double getRadius()
    {
        return radius;
    }

    /**
     * @return its speed and direction, in virtual pixels per second
     */
    public Vector2 getVelocity()
    {
        return velocity;
    }

    /**
     * @return the ability that fired it
     */
    public Ability getSource()
    {
        return source;
    }

    /**
     * @return the damage it does on contact
     */
    public double getDamage()
    {
        return damage;
    }
}
