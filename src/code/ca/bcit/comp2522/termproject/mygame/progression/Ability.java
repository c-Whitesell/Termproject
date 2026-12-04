package ca.bcit.comp2522.termproject.mygame.progression;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import ca.bcit.comp2522.termproject.mygame.combat.Cooldown;
import ca.bcit.comp2522.termproject.mygame.combat.GameWorld;
import ca.bcit.comp2522.termproject.mygame.combat.Player;
import ca.bcit.comp2522.termproject.mygame.combat.StatusEffect;
import ca.bcit.comp2522.termproject.mygame.engine.GameEvent;

/**
 * Something the player can do from an ability slot.
 *
 * Four ideas are kept separate:
 * - acquiring: the run owns an Ability object (see RunState)
 * - equipping: it is placed in one of the six slots (see AbilityBar)
 * - leveling:  levels 1 to MAX_LEVEL, each adding power
 * - evolving:  at the top level, it can take one of its evolution branches
 *
 * Each subclass decides what the ability does in activate(). The cooldown
 * rules are not handled here but by AbilityBar, so every ability follows the
 * same GCD and oGCD rules.
 *
 * A GCD ability can be a combo step: used straight after a given GCD
 * ability, it is stronger (e.g. Bolt, then Lance, then Cleave). AbilityBar
 * tracks the combo and switches the bonus on while the ability is used.
 *
 * @author Connor Whitesell
 * @version 1.0
 */
public abstract class Ability
{
    /**
     * The highest level an ability can reach.
     */
    public static final int MAX_LEVEL = 3;

    /* each level after the first adds this share of power */
    private static final double POWER_PER_LEVEL = 0.25;

    private final String          id;
    private final String          name;
    private final String          shortName;
    private final AbilityType     type;
    private final AbilityCategory category;
    private final Cooldown        cooldown;
    private final List<Evolution> evolutionOptions;
    private StatusEffect          baseOnHitEffect;
    private GameEvent             useEvent;
    private String                comboPreviousId;
    private String                comboPreviousName;
    private double                comboPower;
    private boolean               comboActive;
    private int                   level;
    private Evolution             evolution;

    /**
     * Builds a level 1 ability with no evolution.
     *
     * @param id              a unique id, e.g. "bolt", used by saves and unlocks
     * @param name            the full name
     * @param shortName       a short name that fits on a hotbar slot
     * @param type            GCD or oGCD
     * @param category        the ability's main purpose
     * @param cooldownSeconds the ability's own cooldown; GCD abilities use the
     *                        shared GCD instead, so pass 0 for them
     * @throws IllegalArgumentException if a value is null or cooldownSeconds is negative
     */
    protected Ability(final String          id,
                      final String          name,
                      final String          shortName,
                      final AbilityType     type,
                      final AbilityCategory category,
                      final double          cooldownSeconds)
    {
        if(id == null || name == null || shortName == null || type == null || category == null)
        {
            throw new IllegalArgumentException("The id, names, type and category must not be null");
        }

        this.id                = id;
        this.name              = name;
        this.shortName         = shortName;
        this.type              = type;
        this.category          = category;
        this.cooldown          = new Cooldown(cooldownSeconds);
        this.evolutionOptions  = new ArrayList<>();
        this.baseOnHitEffect   = null;
        this.useEvent          = GameEvent.ABILITY_USED;
        this.comboPreviousId   = null;
        this.comboPreviousName = null;
        this.comboPower        = 1.0;
        this.comboActive       = false;
        this.level             = 1;
        this.evolution         = null;
    }

    /**
     * Does what the ability does. Only called by AbilityBar, once it has
     * checked the cooldowns.
     *
     * @param world the current encounter
     * @param user  the player using the ability
     */
    public abstract void activate(final GameWorld world,
                                  final Player    user);

    /**
     * @return one sentence saying what the ability does at its current
     *         level, e.g. "Fires 1 projectile for 30 damage."
     */
    public abstract String describe();

    /**
     * Adds an evolution branch this ability can take at its top level.
     *
     * @param option the evolution
     */
    public void addEvolutionOption(final Evolution option)
    {
        evolutionOptions.add(option);
    }

    /**
     * Sets a status effect every hit of this ability applies to the boss.
     * An evolution with its own on-hit effect replaces it.
     *
     * @param effect the effect, or null for none
     */
    public void setBaseOnHitEffect(final StatusEffect effect)
    {
        baseOnHitEffect = effect;
    }

    /**
     * Sets the event recorded each time the ability is used, which decides
     * the sound it makes (e.g. ABILITY_ZAP for a bolt).
     *
     * @param event one of the ABILITY_ events
     * @throws IllegalArgumentException if event is null
     */
    public void setUseEvent(final GameEvent event)
    {
        if(event == null)
        {
            throw new IllegalArgumentException("The use event must not be null");
        }

        useEvent = event;
    }

    /**
     * @return the event recorded each time the ability is used
     */
    public GameEvent getUseEvent()
    {
        return useEvent;
    }

    /**
     * Makes this ability a combo step: used straight after the given GCD
     * ability, it is stronger.
     *
     * @param previousId   the id of the ability that must come just before
     * @param previousName that ability's name, for descriptions
     * @param power        what the ability's power is multiplied by in the combo
     * @throws IllegalArgumentException if a name is null or power is below 1
     */
    public void setCombo(final String previousId,
                         final String previousName,
                         final double power)
    {
        if(previousId == null || previousName == null || power < 1.0)
        {
            throw new IllegalArgumentException("A combo needs the previous ability and a bonus of at least 1");
        }

        comboPreviousId   = previousId;
        comboPreviousName = previousName;
        comboPower        = power;
    }

    /**
     * @return the id of the ability this one combos from, or null if it is
     *         not a combo step
     */
    public String getComboPreviousId()
    {
        return comboPreviousId;
    }

    /**
     * Switches the combo bonus on or off. AbilityBar switches it on only
     * while the ability is being used as a combo step.
     *
     * @param active true while the ability is used in a combo
     */
    public void setComboActive(final boolean active)
    {
        comboActive = active;
    }

    /**
     * @return a sentence about the ability's combo, e.g. " Combo: after
     *         Arcane Bolt, 40% stronger.", or "" if it has none
     */
    public String describeCombo()
    {
        if(comboPreviousId == null)
        {
            return "";
        }

        return String.format(" Combo: after %s, %d%% stronger.",
                             comboPreviousName, Math.round((comboPower - 1.0) * 100.0));
    }

    /**
     * @return true if the ability is below its top level
     */
    public boolean canLevelUp()
    {
        return level < MAX_LEVEL;
    }

    /**
     * Raises the ability by one level.
     *
     * @throws IllegalStateException if it is already at its top level
     */
    public void levelUp()
    {
        if(!canLevelUp())
        {
            throw new IllegalStateException(name + " is already at its top level");
        }

        level++;
    }

    /**
     * @return true if the ability is at its top level and has not evolved yet
     */
    public boolean canEvolve()
    {
        return level == MAX_LEVEL && evolution == null && !evolutionOptions.isEmpty();
    }

    /**
     * Evolves the ability into one of its branches.
     *
     * @param chosen one of this ability's evolution options
     * @throws IllegalStateException    if the ability cannot evolve now
     * @throws IllegalArgumentException if chosen is not one of its options
     */
    public void evolve(final Evolution chosen)
    {
        if(!canEvolve())
        {
            throw new IllegalStateException(name + " cannot evolve now");
        }

        if(!evolutionOptions.contains(chosen))
        {
            throw new IllegalArgumentException(chosen.getName() + " is not an evolution of " + name);
        }

        evolution = chosen;
    }

    /**
     * @return how strong the ability is compared with level 1 and no
     *         evolution; damage, shields and healing are multiplied by this
     */
    public double getPower()
    {
        double power;

        power = 1.0 + POWER_PER_LEVEL * (level - 1);

        if(evolution != null)
        {
            power *= evolution.getPower();
        }

        if(comboActive)
        {
            power *= comboPower;
        }

        return power;
    }

    /**
     * @return a fresh copy of the status effect this ability's hits apply to
     *         the boss, or null if they apply none
     */
    public StatusEffect createOnHitEffect()
    {
        if(evolution != null && evolution.getOnHitEffect() != null)
        {
            return evolution.getOnHitEffect().freshCopy();
        }

        if(baseOnHitEffect != null)
        {
            return baseOnHitEffect.freshCopy();
        }

        return null;
    }

    /**
     * @return extra critical chance for this ability's hits
     */
    public double getCritChanceBonus()
    {
        return evolution == null ? 0.0 : evolution.getCritChanceBonus();
    }

    /**
     * @return what this ability's own cooldown is multiplied by
     */
    public double getCooldownMultiplier()
    {
        return evolution == null ? 1.0 : evolution.getCooldownMultiplier();
    }

    /**
     * @return projectiles added by the evolution
     */
    public int getExtraProjectiles()
    {
        return evolution == null ? 0 : evolution.getExtraProjectiles();
    }

    /**
     * @return health restored each time the ability is used
     */
    public double getHealOnUse()
    {
        return evolution == null ? 0.0 : evolution.getHealOnUse();
    }

    /**
     * @return health restored each time the ability hits the boss
     */
    public double getHealOnHit()
    {
        return evolution == null ? 0.0 : evolution.getHealOnHit();
    }

    /**
     * @return the id
     */
    public String getId()
    {
        return id;
    }

    /**
     * @return the full name
     */
    public String getName()
    {
        return name;
    }

    /**
     * @return the full name, plus the evolution's name once evolved, e.g.
     *         "Arcane Bolt (Overcharge)"
     */
    public String getDisplayName()
    {
        if(evolution == null)
        {
            return name;
        }

        return name + " (" + evolution.getName() + ")";
    }

    /**
     * @return the short name for the hotbar
     */
    public String getShortName()
    {
        return shortName;
    }

    /**
     * @return GCD or oGCD
     */
    public AbilityType getType()
    {
        return type;
    }

    /**
     * @return the ability's main purpose
     */
    public AbilityCategory getCategory()
    {
        return category;
    }

    /**
     * @return the current level, from 1 to MAX_LEVEL
     */
    public int getLevel()
    {
        return level;
    }

    /**
     * @return the chosen evolution, or null if the ability has not evolved
     */
    public Evolution getEvolution()
    {
        return evolution;
    }

    /**
     * @return the evolution branches (read-only)
     */
    public List<Evolution> getEvolutionOptions()
    {
        return Collections.unmodifiableList(evolutionOptions);
    }

    /**
     * @return the ability's own cooldown (always ready for GCD abilities)
     */
    public Cooldown getCooldown()
    {
        return cooldown;
    }
}
