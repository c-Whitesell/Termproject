package ca.bcit.comp2522.termproject.mygame.progression;

import ca.bcit.comp2522.termproject.mygame.combat.Cooldown;
import ca.bcit.comp2522.termproject.mygame.combat.GameWorld;
import ca.bcit.comp2522.termproject.mygame.combat.Player;
import ca.bcit.comp2522.termproject.mygame.engine.GameConfig;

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
 * - GCD combos: if a GCD ability lists the previous GCD as its combo step
 *   (e.g. Lance after Bolt) and the combo window is still open, it gets its
 *   combo bonus. Any other GCD, or waiting too long, breaks the combo.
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
    private final Cooldown  comboWindow;
    private int             queuedSlot;
    private double          gcdMultiplier;
    private double          cooldownMultiplier;
    private String          lastGcdId;
    private int             comboStep;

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
        this.gcdMultiplier      = 1.0;
        this.cooldownMultiplier = 1.0;
        this.comboWindow        = new Cooldown(GameConfig.COMBO_WINDOW_SECONDS);
        this.lastGcdId          = null;
        this.comboStep          = 0;
    }

    /**
     * @param ability an ability
     * @return true if using it now would continue the current combo
     */
    public boolean isNextInCombo(final Ability ability)
    {
        return ability != null &&
               ability.getType() == AbilityType.GCD &&
               ability.getComboPreviousId() != null &&
               !comboWindow.isReady() &&
               ability.getComboPreviousId().equals(lastGcdId);
    }

    /**
     * @return how many steps the current combo has (1 after its first
     *         ability), or 0 when no combo is open
     */
    public int getComboStep()
    {
        if(comboWindow.isReady())
        {
            return 0;
        }

        return comboStep;
    }

    /**
     * Takes the player's speed stats into account from now on.
     *
     * @param stats the run's stats
     */
    public void applyStats(final PlayerStats stats)
    {
        gcdMultiplier      = stats.getGcdMultiplier();
        cooldownMultiplier = stats.getCooldownMultiplier();
    }

    /**
     * Makes every ability ready, e.g. at the start of a fight.
     */
    public void resetCooldowns()
    {
        globalCooldown.start(0.0);
        comboWindow.start(0.0);
        queuedSlot = NOTHING_QUEUED;
        lastGcdId  = null;
        comboStep  = 0;

        for(final Ability ability : slots)
        {
            if(ability != null)
            {
                ability.getCooldown().start(0.0);
            }
        }
    }

    /**
     * Takes time off every oGCD cooldown, e.g. when a critical hit lands
     * with the Momentum passive.
     *
     * @param seconds the time to take off
     */
    public void reduceOffGlobalCooldowns(final double seconds)
    {
        for(final Ability ability : slots)
        {
            if(ability != null && ability.getType() == AbilityType.OGCD)
            {
                ability.getCooldown().update(seconds);
            }
        }
    }

    /**
     * @param ability an ability
     * @return the slot holding it, or -1 if it is not equipped
     */
    public int findSlot(final Ability ability)
    {
        for(int i = 0; i < NUM_SLOTS; i++)
        {
            if(slots[i] == ability)
            {
                return i;
            }
        }

        return -1;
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
        comboWindow.update(seconds);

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
        final boolean combo;

        combo = isNextInCombo(ability);
        globalCooldown.start(globalCooldown.getDuration() * gcdMultiplier);
        queuedSlot = NOTHING_QUEUED;

        /* the bonus is only switched on while this one use happens */
        ability.setComboActive(combo);
        use(ability, world, user);
        ability.setComboActive(false);

        if(combo)
        {
            comboStep++;

            if(world != null)
            {
                world.announce("Combo " + comboStep + "!");
            }
        }
        else
        {
            comboStep = 1;
        }

        lastGcdId = ability.getId();
        comboWindow.start();
    }

    private boolean activateOffGlobal(final Ability   ability,
                                      final GameWorld world,
                                      final Player    user)
    {
        final Cooldown cooldown;

        cooldown = ability.getCooldown();

        if(!cooldown.isReady())
        {
            return false;
        }

        cooldown.start(cooldown.getDuration() * ability.getCooldownMultiplier() * cooldownMultiplier);
        use(ability, world, user);

        return true;
    }

    /* every ability's own effect, plus any healing its evolution adds */
    private static void use(final Ability   ability,
                            final GameWorld world,
                            final Player    user)
    {
        ability.activate(world, user);

        /* the tests use the bar without a world */
        if(world == null)
        {
            return;
        }

        world.recordEvent(ability.getUseEvent());

        if(ability.getHealOnUse() > 0.0)
        {
            world.healPlayer(ability.getHealOnUse());
        }
    }

    private static void validateSlot(final int slot)
    {
        if(slot < 0 || slot >= NUM_SLOTS)
        {
            throw new IllegalArgumentException("Slot must be from 0 to " + (NUM_SLOTS - 1));
        }
    }
}
