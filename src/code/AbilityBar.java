/**
 * The player's six ability slots and the cooldown rules that apply to them.
 *
 * - GCD abilities share one global cooldown: using any of them starts it,
 *   and none of them can be used again until it is over.
 * - oGCD abilities each have their own cooldown and ignore the GCD, so they
 *   can be used ("weaved") between GCD abilities.
 * - A GCD ability pressed shortly before the GCD is over is queued and fires
 *   the moment it is ready, so the player does not have to time presses
 *   perfectly.
 *
 * Movement and dodging are not affected by any of this.
 *
 * @author Connor Whitesell
 * @version 1.0
 */
public class AbilityBar
{
    /**
     * The number of ability slots.
     */
    public static final int NUM_SLOTS = 6;

    private static final int NOTHING_QUEUED = -1;

    private final Ability[] slots;
    private final Cooldown  globalCooldown;
    private final double    queueWindowSeconds;
    private int             queuedSlot;

    /**
     * Builds an empty bar.
     *
     * @param gcdSeconds         the length of the global cooldown
     * @param queueWindowSeconds how early a GCD ability can be pressed and
     *                           still be queued
     */
    public AbilityBar(final double gcdSeconds,
                      final double queueWindowSeconds)
    {
        this.slots              = new Ability[NUM_SLOTS];
        this.globalCooldown     = new Cooldown(gcdSeconds);
        this.queueWindowSeconds = queueWindowSeconds;
        this.queuedSlot         = NOTHING_QUEUED;
    }

    /**
     * Puts an ability in a slot, replacing whatever was there.
     *
     * @param slot    the slot, from 0 to 5
     * @param ability the ability, or null to empty the slot
     * @throws IllegalArgumentException if slot is out of range
     */
    public void equip(final int     slot,
                      final Ability ability)
    {
        validateSlot(slot);
        slots[slot] = ability;
    }

    /**
     * @param slot the slot, from 0 to 5
     * @return the ability in the slot, or null if it is empty
     * @throws IllegalArgumentException if slot is out of range
     */
    public Ability getAbility(final int slot)
    {
        validateSlot(slot);
        return slots[slot];
    }

    /**
     * @return the shared global cooldown
     */
    public Cooldown getGlobalCooldown()
    {
        return globalCooldown;
    }

    /**
     * Tries to use the ability in a slot. Empty slots and abilities still on
     * cooldown do nothing, except that a GCD ability pressed near the end of
     * the GCD is queued.
     *
     * @param slot  the slot, from 0 to 5
     * @param world the current encounter
     * @param user  the player
     * @return true if the ability was used right away
     * @throws IllegalArgumentException if slot is out of range
     */
    public boolean tryActivate(final int       slot,
                               final GameWorld world,
                               final Player    user)
    {
        final Ability ability;

        ability = getAbility(slot);

        if(ability == null)
        {
            return false;
        }

        if(ability.getType() == AbilityType.OGCD)
        {
            return activateOffGlobal(ability, world, user);
        }

        if(globalCooldown.isReady())
        {
            activateGlobal(ability, world, user);
            return true;
        }

        if(globalCooldown.getRemaining() <= queueWindowSeconds)
        {
            queuedSlot = slot;
        }

        return false;
    }

    /**
     * Counts all cooldowns down and fires a queued GCD ability if the GCD
     * has just finished.
     *
     * @param seconds the time that has passed
     * @param world   the current encounter
     * @param user    the player
     */
    public void update(final double    seconds,
                       final GameWorld world,
                       final Player    user)
    {
        globalCooldown.update(seconds);

        for(final Ability ability : slots)
        {
            if(ability != null)
            {
                ability.getCooldown().update(seconds);
            }
        }

        if(queuedSlot != NOTHING_QUEUED && globalCooldown.isReady())
        {
            final Ability queued;

            queued     = slots[queuedSlot];
            queuedSlot = NOTHING_QUEUED;

            if(queued != null)
            {
                activateGlobal(queued, world, user);
            }
        }
    }

    private void activateGlobal(final Ability   ability,
                                final GameWorld world,
                                final Player    user)
    {
        globalCooldown.start();
        queuedSlot = NOTHING_QUEUED;
        ability.activate(world, user);
    }

    private static boolean activateOffGlobal(final Ability   ability,
                                             final GameWorld world,
                                             final Player    user)
    {
        if(!ability.getCooldown().isReady())
        {
            return false;
        }

        ability.getCooldown().start();
        ability.activate(world, user);

        return true;
    }

    private static void validateSlot(final int slot)
    {
        if(slot < 0 || slot >= NUM_SLOTS)
        {
            throw new IllegalArgumentException("Slot must be from 0 to " + (NUM_SLOTS - 1));
        }
    }
}
