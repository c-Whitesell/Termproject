import java.util.function.Consumer;

/**
 * A passive upgrade for the current run, such as more health or more
 * critical chance. What it does is given as a lambda that changes the
 * player's stats.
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

    /**
     * Builds a passive.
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
        if(id == null || name == null || description == null || effect == null)
        {
            throw new IllegalArgumentException("A passive needs an id, name, description and effect");
        }

        this.id          = id;
        this.name        = name;
        this.description = description;
        this.unique      = unique;
        this.effect      = effect;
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
