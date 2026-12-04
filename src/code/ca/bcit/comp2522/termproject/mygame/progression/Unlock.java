package ca.bcit.comp2522.termproject.mygame.progression;

/**
 * Something that can be bought with Embers and stays unlocked for every
 * future run.
 *
 * @author Connor Whitesell
 * @version 1.0
 */
public class Unlock
{
    private final String id;
    private final String name;
    private final String description;
    private final int    cost;

    /**
     * Builds an unlock.
     *
     * @param id          a unique id (an ability id for ability unlocks)
     * @param name        the name shown in the shop
     * @param description what it gives
     * @param cost        its price in Embers
     * @throws IllegalArgumentException if a value is null or cost is negative
     */
    public Unlock(final String id,
                  final String name,
                  final String description,
                  final int    cost)
    {
        if(id == null || name == null || description == null || cost < 0)
        {
            throw new IllegalArgumentException("An unlock needs an id, a name, a description and a price");
        }

        this.id          = id;
        this.name        = name;
        this.description = description;
        this.cost        = cost;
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
     * @return what it gives
     */
    public String getDescription()
    {
        return description;
    }

    /**
     * @return its price in Embers
     */
    public int getCost()
    {
        return cost;
    }
}
