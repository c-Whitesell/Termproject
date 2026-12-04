package ca.bcit.comp2522.termproject.mygame.progression;

import java.util.function.Consumer;

/**
 * A passive upgrade for the current run, such as more health or more
 * critical chance. What it does is given as a lambda that changes the
 * player's stats.
 *
 * Some synergy passives only make sense once another passive is owned
 * (Chain Reaction needs explosions to chain); those name the passive they
 * need, and rewards only offer them once the run has it.
 *
 * @author Connor Whitesell
 * @version 1.0
 */
public class Passive
{
    private final String                id;
    private final String                name;
    private final String                description;
    private final boolean               unique;
    private final Consumer<PlayerStats> effect;
    private final String                requiredId;

    /**
     * Builds a passive that needs no other passive first.
     *
     * @param id          a unique id
     * @param name        the name shown on reward cards
     * @param description what it does
     * @param unique      true if it can only be taken once per run
     * @param effect      changes the player's stats when taken
     * @throws IllegalArgumentException if a value is null
     */
    public Passive(final String                id,
                   final String                name,
                   final String                description,
                   final boolean               unique,
                   final Consumer<PlayerStats> effect)
    {
        this(id, name, description, unique, effect, null);
    }

    /**
     * Builds a passive that may need another passive first.
     *
     * @param id          a unique id
     * @param name        the name shown on reward cards
     * @param description what it does
     * @param unique      true if it can only be taken once per run
     * @param effect      changes the player's stats when taken
     * @param requiredId  the id of a passive the run must already have
     *                    before this one is offered, or null for none
     * @throws IllegalArgumentException if a value other than requiredId is null
     */
    public Passive(final String                id,
                   final String                name,
                   final String                description,
                   final boolean               unique,
                   final Consumer<PlayerStats> effect,
                   final String                requiredId)
    {
        if(id == null || name == null || description == null || effect == null)
        {
            throw new IllegalArgumentException("A passive needs an id, name, description and effect");
        }

        this.id          = id;
        this.name        = name;
        this.description = description;
        this.unique      = unique;
        this.effect      = effect;
        this.requiredId  = requiredId;
    }

    /**
     * Applies the passive to the player's stats.
     *
     * @param stats the stats to change
     */
    public void applyTo(final PlayerStats stats)
    {
        effect.accept(stats);
    }

    /**
     * @param run the current run
     * @return true if the run has what this passive needs to be offered
     */
    public boolean isAvailableTo(final RunState run)
    {
        return requiredId == null || run.hasPassive(requiredId);
    }

    /**
     * @return the id
     */
    public String getId()
    {
        return id;
    }

    /**
     * @return the name
     */
    public String getName()
    {
        return name;
    }

    /**
     * @return what the passive does
     */
    public String getDescription()
    {
        return description;
    }

    /**
     * @return true if it can only be taken once per run
     */
    public boolean isUnique()
    {
        return unique;
    }
}
