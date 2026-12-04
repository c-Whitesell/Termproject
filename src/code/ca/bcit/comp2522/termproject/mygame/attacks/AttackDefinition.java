package ca.bcit.comp2522.termproject.mygame.attacks;

import ca.bcit.comp2522.termproject.mygame.combat.StatusEffect;

/**
 * The description of one boss attack: its name, its zones, how it is aimed,
 * how much damage it does and how long each part of it lasts.
 *
 * An attack goes through four stages:
 * 1. telegraph - the zones are shown on the floor for windupSeconds
 * 2. lock      - a tracking attack stops following the player lockSeconds
 *                before it lands
 * 3. resolve   - anyone standing in a zone is hit
 * 4. recovery  - the boss waits recoverySeconds before its next attack
 *
 * An attack may also apply a status effect to anyone it hits. A lethal
 * attack kills whoever it hits, whatever their health, shield or damage
 * reduction; only a dodge (or being outside it) saves the player. Lethal
 * attacks keep milestone bosses dangerous for even the strongest builds.
 *
 * A definition is never changed; each use of it creates an ActiveAttack.
 *
 * @author Connor Whitesell
 * @version 1.0
 */
public class AttackDefinition
{
    private final String       name;
    private final Targeting    targeting;
    private final ShapeFactory shapes;
    private final double       damage;
    private final double       windupSeconds;
    private final double       lockSeconds;
    private final double       recoverySeconds;
    private final StatusEffect effect;
    private final boolean      lethal;

    /**
     * Builds an attack definition with no status effect.
     *
     * @param name            the name shown while the boss casts it
     * @param targeting       how the attack is aimed
     * @param shapes          builds the zones
     * @param damage          damage to anyone standing in a zone
     * @param windupSeconds   how long the telegraph is shown before it lands
     * @param lockSeconds     for TRACK_PLAYER, how long before landing it
     *                        stops following the player; ignored otherwise
     * @param recoverySeconds how long the boss waits afterwards
     * @throws IllegalArgumentException as for the full constructor
     */
    public AttackDefinition(final String       name,
                            final Targeting    targeting,
                            final ShapeFactory shapes,
                            final double       damage,
                            final double       windupSeconds,
                            final double       lockSeconds,
                            final double       recoverySeconds)
    {
        this(name, targeting, shapes, damage, windupSeconds, lockSeconds, recoverySeconds, null);
    }

    /**
     * Builds an attack definition.
     *
     * @param name            the name shown while the boss casts it
     * @param targeting       how the attack is aimed
     * @param shapes          builds the zones
     * @param damage          damage to anyone standing in a zone
     * @param windupSeconds   how long the telegraph is shown before it lands
     * @param lockSeconds     for TRACK_PLAYER, how long before landing it
     *                        stops following the player; ignored otherwise
     * @param recoverySeconds how long the boss waits afterwards
     * @param effect          the status effect given to anyone hit, or null for none
     * @throws IllegalArgumentException if a value is null, a number is
     *                                  negative, the wind-up is not positive or
     *                                  the lock is longer than the wind-up
     */
    public AttackDefinition(final String       name,
                            final Targeting    targeting,
                            final ShapeFactory shapes,
                            final double       damage,
                            final double       windupSeconds,
                            final double       lockSeconds,
                            final double       recoverySeconds,
                            final StatusEffect effect)
    {
        if(name == null || targeting == null || shapes == null)
        {
            throw new IllegalArgumentException("The name, targeting and shapes must not be null");
        }

        if(damage < 0.0 || windupSeconds <= 0.0 || lockSeconds < 0.0 ||
           lockSeconds > windupSeconds || recoverySeconds < 0.0)
        {
            throw new IllegalArgumentException("Invalid timing or damage for " + name);
        }

        this.name            = name;
        this.targeting       = targeting;
        this.shapes          = shapes;
        this.damage          = damage;
        this.windupSeconds   = windupSeconds;
        this.lockSeconds     = lockSeconds;
        this.recoverySeconds = recoverySeconds;
        this.effect          = effect;
        this.lethal          = false;
    }

    /* used by withPace and asLethal to copy a definition with changes */
    private AttackDefinition(final AttackDefinition original,
                             final double           pace,
                             final boolean          lethal)
    {
        this.name            = original.name;
        this.targeting       = original.targeting;
        this.shapes          = original.shapes;
        this.damage          = original.damage;
        this.windupSeconds   = original.windupSeconds * pace;
        this.lockSeconds     = original.lockSeconds * pace;
        this.recoverySeconds = original.recoverySeconds * pace;
        this.effect          = original.effect;
        this.lethal          = lethal;
    }

    /**
     * @return a copy of this attack that kills whoever it hits
     */
    public AttackDefinition asLethal()
    {
        return new AttackDefinition(this, 1.0, true);
    }

    /**
     * @return true if the attack kills whoever it hits
     */
    public boolean isLethal()
    {
        return lethal;
    }

    /**
     * Makes a faster or slower version of this attack, e.g. for a later
     * boss phase. Damage and shapes stay the same.
     *
     * @param pace what every timing is multiplied by (below 1 is faster)
     * @return the new definition
     * @throws IllegalArgumentException if pace is not positive
     */
    public AttackDefinition withPace(final double pace)
    {
        if(pace <= 0.0)
        {
            throw new IllegalArgumentException("The pace must be positive");
        }

        return new AttackDefinition(this, pace, lethal);
    }

    /**
     * @return true if the attack applies a status effect
     */
    public boolean hasEffect()
    {
        return effect != null;
    }

    /**
     * @return a fresh copy of the status effect to apply to someone who was
     *         hit, or null if the attack has none
     */
    public StatusEffect createEffect()
    {
        if(effect == null)
        {
            return null;
        }

        return effect.freshCopy();
    }

    /**
     * @return the attack's name
     */
    public String getName()
    {
        return name;
    }

    /**
     * @return how the attack is aimed
     */
    public Targeting getTargeting()
    {
        return targeting;
    }

    /**
     * @return builds the attack's zones
     */
    public ShapeFactory getShapes()
    {
        return shapes;
    }

    /**
     * @return damage to anyone standing in a zone
     */
    public double getDamage()
    {
        return damage;
    }

    /**
     * @return seconds the telegraph is shown before it lands
     */
    public double getWindupSeconds()
    {
        return windupSeconds;
    }

    /**
     * @return seconds before landing that a tracking attack stops following
     */
    public double getLockSeconds()
    {
        return lockSeconds;
    }

    /**
     * @return seconds the boss waits after the attack
     */
    public double getRecoverySeconds()
    {
        return recoverySeconds;
    }
}
