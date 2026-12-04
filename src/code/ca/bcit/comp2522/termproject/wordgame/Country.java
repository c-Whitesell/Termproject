package ca.bcit.comp2522.termproject.wordgame;

/**
 * Represents one country in the geography trivia game: its name,
 * its capital city and three facts about it.
 *
 * Instances are immutable: all fields are final and the facts array
 * is copied on the way in and on the way out so that no outside code
 * can change it.
 *
 * @author Connor Whitesell
 * @version 1.0
 */
public class Country
{
    private static final int NUM_FACTS = 3;

    private final String   name;
    private final String   capitalCityName;
    private final String[] facts;

    /**
     * Builds a Country.
     *
     * @param name            the country name, e.g. "Canada"
     * @param capitalCityName the capital city, e.g. "Ottawa"
     * @param facts           exactly three facts about the country
     * @throws IllegalArgumentException if the name or capital is null or
     *                                  blank, or facts is null, is not of
     *                                  length three, or holds a null or
     *                                  blank fact
     */
    public Country(final String   name,
                   final String   capitalCityName,
                   final String[] facts)
    {
        validateText(name, "name");
        validateText(capitalCityName, "capital city name");
        validateFacts(facts);

        this.name            = name;
        this.capitalCityName = capitalCityName;
        this.facts           = new String[NUM_FACTS];

        for(int i = 0; i < NUM_FACTS; i++)
        {
            this.facts[i] = facts[i];
        }
    }

    /**
     * @return the country name
     */
    public String getName()
    {
        return name;
    }

    /**
     * @return the capital city name
     */
    public String getCapitalCityName()
    {
        return capitalCityName;
    }

    /**
     * @return a copy of the three facts about this country
     */
    public String[] getFacts()
    {
        final String[] copy;

        copy = new String[NUM_FACTS];

        for(int i = 0; i < NUM_FACTS; i++)
        {
            copy[i] = facts[i];
        }

        return copy;
    }

    private static void validateText(final String text,
                                     final String description)
    {
        if(text == null || text.trim().isEmpty())
        {
            throw new IllegalArgumentException("The " + description +
                                               " must not be null or blank");
        }
    }

    private static void validateFacts(final String[] facts)
    {
        if(facts == null || facts.length != NUM_FACTS)
        {
            throw new IllegalArgumentException("A country must have exactly " +
                                               NUM_FACTS + " facts");
        }

        for(final String fact : facts)
        {
            validateText(fact, "fact");
        }
    }
}
