package ca.bcit.comp2522.termproject.mygame.attacks;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import ca.bcit.comp2522.termproject.mygame.combat.Boss;
import ca.bcit.comp2522.termproject.mygame.engine.GameConfig;
import ca.bcit.comp2522.termproject.mygame.engine.Vector2;

/**
 * Everything needed to build a boss: its name, size, health, phases, how
 * fast it walks, and whether it is a milestone (a fight the player can retry
 * without losing the run).
 * A definition is loaded once (from code or a data file) and builds a fresh
 * Boss each time the encounter starts.
 *
 * @author Connor Whitesell
 * @version 1.0
 */
public class BossDefinition
{
    private final String          name;
    private final double          maxHealth;
    private final double          hitboxRadius;
    private final double          visualRadius;
    private final double          openingDelay;
    private final String          color;
    private final String          description;
    private final List<BossPhase> phases;
    private final boolean         milestone;
    private final double          moveSpeed;
    private final String          sprite;

    /**
     * Builds a boss definition with no description.
     *
     * @param name         the boss's name
     * @param maxHealth    its maximum hit points
     * @param hitboxRadius the radius of its hitbox
     * @param visualRadius the radius it is drawn at
     * @param openingDelay seconds before its first attack
     * @param color        its colour as a web colour, e.g. "#b5452b"
     * @param phases       its phases, starting with the one at full health
     * @throws IllegalArgumentException as for the full constructor
     */
    public BossDefinition(final String          name,
                          final double          maxHealth,
                          final double          hitboxRadius,
                          final double          visualRadius,
                          final double          openingDelay,
                          final String          color,
                          final List<BossPhase> phases)
    {
        this(name, maxHealth, hitboxRadius, visualRadius, openingDelay, color, "", phases);
    }

    /**
     * Builds a boss definition.
     *
     * @param name         the boss's name
     * @param maxHealth    its maximum hit points
     * @param hitboxRadius the radius of its hitbox
     * @param visualRadius the radius it is drawn at
     * @param openingDelay seconds before its first attack
     * @param color        its colour as a web colour, e.g. "#b5452b"
     * @param description  a hint shown before the fight
     * @param phases       its phases, starting with the one at full health
     * @throws IllegalArgumentException if a value is null, there are no
     *                                  phases, or the first phase does not start
     *                                  at full health
     */
    public BossDefinition(final String          name,
                          final double          maxHealth,
                          final double          hitboxRadius,
                          final double          visualRadius,
                          final double          openingDelay,
                          final String          color,
                          final String          description,
                          final List<BossPhase> phases)
    {
        if(name == null || color == null || description == null || phases == null || phases.isEmpty())
        {
            throw new IllegalArgumentException("A boss needs a name, a colour and at least one phase");
        }

        if(phases.get(0).getHealthThreshold() < 1.0)
        {
            throw new IllegalArgumentException("The first phase of " + name +
                                               " must start at full health (1.0)");
        }

        this.name         = name;
        this.maxHealth    = maxHealth;
        this.hitboxRadius = hitboxRadius;
        this.visualRadius = visualRadius;
        this.openingDelay = openingDelay;
        this.color        = color;
        this.description  = description;
        this.phases       = new ArrayList<>(phases);
        this.milestone    = false;
        this.moveSpeed    = GameConfig.BOSS_MOVE_SPEED;
        this.sprite       = "";
    }

    /* used by the "with" methods to copy a definition with one change */
    private BossDefinition(final BossDefinition original,
                           final boolean        milestone,
                           final double         moveSpeed,
                           final String         sprite)
    {
        this.name         = original.name;
        this.maxHealth    = original.maxHealth;
        this.hitboxRadius = original.hitboxRadius;
        this.visualRadius = original.visualRadius;
        this.openingDelay = original.openingDelay;
        this.color        = original.color;
        this.description  = original.description;
        this.phases       = original.phases;
        this.milestone    = milestone;
        this.moveSpeed    = moveSpeed;
        this.sprite       = sprite;
    }

    /**
     * @param isMilestone true if dying to this boss restarts the fight
     *                    instead of ending the run
     * @return a copy with this change
     */
    public BossDefinition withMilestone(final boolean isMilestone)
    {
        return new BossDefinition(this, isMilestone, moveSpeed, sprite);
    }

    /**
     * @param speed how fast the boss walks during MoveSteps, in virtual
     *              pixels per second
     * @return a copy with this change
     * @throws IllegalArgumentException if speed is not positive
     */
    public BossDefinition withMoveSpeed(final double speed)
    {
        if(speed <= 0.0)
        {
            throw new IllegalArgumentException("The move speed must be positive");
        }

        return new BossDefinition(this, milestone, speed, sprite);
    }

    /**
     * @param spriteName the name of the boss's sprite file (without .txt),
     *                   or "" to draw it as a plain circle
     * @return a copy with this change
     */
    public BossDefinition withSprite(final String spriteName)
    {
        return new BossDefinition(this, milestone, moveSpeed, spriteName);
    }

    /**
     * @return the name of the boss's sprite, or "" for none
     */
    public String getSprite()
    {
        return sprite;
    }

    /**
     * @return true if dying to this boss restarts the fight instead of ending the run
     */
    public boolean isMilestone()
    {
        return milestone;
    }

    /**
     * @return how fast the boss walks
     */
    public double getMoveSpeed()
    {
        return moveSpeed;
    }

    /**
     * Builds a fresh boss from this definition.
     *
     * @param position where the boss stands
     * @return the boss, at full health and in its first phase
     */
    public Boss createBoss(final Vector2 position)
    {
        return new Boss(this, position);
    }

    /**
     * @return the boss's name
     */
    public String getName()
    {
        return name;
    }

    /**
     * @return its maximum hit points
     */
    public double getMaxHealth()
    {
        return maxHealth;
    }

    /**
     * @return the radius of its hitbox
     */
    public double getHitboxRadius()
    {
        return hitboxRadius;
    }

    /**
     * @return the radius it is drawn at
     */
    public double getVisualRadius()
    {
        return visualRadius;
    }

    /**
     * @return seconds before its first attack
     */
    public double getOpeningDelay()
    {
        return openingDelay;
    }

    /**
     * @return its colour as a web colour
     */
    public String getColor()
    {
        return color;
    }

    /**
     * @return a hint shown before the fight (may be empty)
     */
    public String getDescription()
    {
        return description;
    }

    /**
     * @return its phases, in order (read-only)
     */
    public List<BossPhase> getPhases()
    {
        return Collections.unmodifiableList(phases);
    }
}
