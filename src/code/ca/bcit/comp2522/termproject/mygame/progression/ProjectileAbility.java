package ca.bcit.comp2522.termproject.mygame.progression;

import ca.bcit.comp2522.termproject.mygame.combat.GameWorld;
import ca.bcit.comp2522.termproject.mygame.combat.Player;
import ca.bcit.comp2522.termproject.mygame.combat.Projectile;
import ca.bcit.comp2522.termproject.mygame.engine.Vector2;

/**
 * Fires one or more projectiles towards the mouse. With more than one, they
 * fan out evenly around the aim direction.
 *
 * @author Connor Whitesell
 * @version 1.0
 */
public class ProjectileAbility extends Ability
{
    private static final double SPEED        = 640.0;
    private static final double RADIUS       = 7.0;
    private static final double LIFE_SECONDS = 1.2;

    private final double damage;
    private final int    count;
    private final double spreadRadians;

    /**
     * Builds a projectile ability.
     *
     * @param id              a unique id
     * @param name            the full name
     * @param shortName       a short name for the hotbar
     * @param type            GCD or oGCD
     * @param cooldownSeconds the ability's own cooldown (0 for GCD abilities)
     * @param damage          damage per projectile at level 1
     * @param count           how many projectiles are fired
     * @param spreadDegrees   the angle between neighbouring projectiles
     * @throws IllegalArgumentException if damage is negative or count is not positive
     */
    public ProjectileAbility(final String      id,
                             final String      name,
                             final String      shortName,
                             final AbilityType type,
                             final double      cooldownSeconds,
                             final double      damage,
                             final int         count,
                             final double      spreadDegrees)
    {
        super(id, name, shortName, type, AbilityCategory.DAMAGE, cooldownSeconds);

        if(damage < 0.0 || count <= 0)
        {
            throw new IllegalArgumentException("Damage must not be negative and count must be positive");
        }

        this.damage        = damage;
        this.count         = count;
        this.spreadRadians = Math.toRadians(spreadDegrees);
    }

    @Override
    public void activate(final GameWorld world,
                         final Player    user)
    {
        final Vector2 aim;
        final Vector2 muzzle;
        final int     total;
        final double  middle;

        aim    = user.getAimDirection();
        muzzle = user.getPosition().add(aim.multiply(user.getRadius()));
        total  = getProjectileCount();
        middle = (total - 1) / 2.0;

        for(int i = 0; i < total; i++)
        {
            final Vector2 direction;

            direction = aim.rotate((i - middle) * spreadRadians);

            world.addProjectile(new Projectile(muzzle,
                                               direction.multiply(SPEED),
                                               RADIUS,
                                               getDamage(),
                                               LIFE_SECONDS,
                                               this));
        }
    }

    @Override
    public String describe()
    {
        final int total;

        total = getProjectileCount();

        if(total == 1)
        {
            return String.format("Fires a projectile for %d damage.", Math.round(getDamage()));
        }

        return String.format("Fires %d projectiles for %d damage each.", total, Math.round(getDamage()));
    }

    /**
     * @return the damage of each projectile at the current level
     */
    public double getDamage()
    {
        return damage * getPower();
    }

    /**
     * @return how many projectiles are fired, including any from the evolution
     */
    public int getProjectileCount()
    {
        return count + getExtraProjectiles();
    }
}
