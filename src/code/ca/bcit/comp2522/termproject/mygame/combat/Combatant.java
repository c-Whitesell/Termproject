package ca.bcit.comp2522.termproject.mygame.combat;

import ca.bcit.comp2522.termproject.mygame.engine.Vector2;

/**
 * Anything in the arena that has health, a round hitbox and status effects,
 * and can be hurt: the player and the bosses.
 *
 * @author Connor Whitesell
 * @version 1.0
 */
public abstract class Combatant
{
    /* how long the white flash lasts after being hit */
    private static final double HIT_FLASH_SECONDS = 0.12;

    private final Health        health;
    private final StatusEffects statusEffects;
    private final double        radius;
    private Vector2             position;
    private double              hitFlashSecondsLeft;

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

        this.position            = position;
        this.radius              = radius;
        this.health              = new Health(maxHealth);
        this.statusEffects       = new StatusEffects();
        this.hitFlashSecondsLeft = 0.0;
    }

    /**
     * Starts the short white flash that shows a hit landed. Only for show.
     */
    public void flashHit()
    {
        hitFlashSecondsLeft = HIT_FLASH_SECONDS;
    }

    /**
     * Fades the hit flash.
     *
     * @param seconds the time that has passed
     */
    public void updateHitFlash(final double seconds)
    {
        hitFlashSecondsLeft = Math.max(0.0, hitFlashSecondsLeft - seconds);
    }

    /**
     * @return how strong the hit flash is, from 1.0 (just hit) to 0.0 (none)
     */
    public double getHitFlash()
    {
        return hitFlashSecondsLeft / HIT_FLASH_SECONDS;
    }

    /**
     * Takes damage from health, made bigger by Vulnerable. Subclasses can
     * override this to apply shields, dodging or other defences.
     *
     * @param amount the incoming damage
     * @return the hit points actually lost
     */
    public double takeDamage(final double amount)
    {
        return health.damage(amount * statusEffects.getDamageTakenMultiplier());
    }

    /**
     * Applies a status effect, replacing any effect of the same kind.
     *
     * @param effect the effect
     */
    public void applyStatus(final StatusEffect effect)
    {
        statusEffects.apply(effect);
    }

    /**
     * Ages the status effects. Burn damage goes straight to health: it
     * ignores shields and dodging, so a burn has to be avoided, not dodged
     * after the fact.
     *
     * @param seconds the time that has passed
     * @return the hit points lost to burns during this time
     */
    public double updateStatusEffects(final double seconds)
    {
        final double damage;

        damage = statusEffects.update(seconds);

        if(damage > 0.0)
        {
            return health.damage(damage);
        }

        return 0.0;
    }

    /**
     * @return the active status effects
     */
    public StatusEffects getStatusEffects()
    {
        return statusEffects;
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
