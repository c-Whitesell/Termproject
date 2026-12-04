package ca.bcit.comp2522.termproject.numbergame;

/**
 * Behaviour shared by the cumulative statistics of games: counting the games
 * played, working out an average per game, and wording counts correctly
 * ("1 game", "2 games"). Each game decides what else it tracks and how its
 * summary reads.
 *
 * @author Connor Whitesell
 * @version 1.0
 */
public abstract class GameStatistics
{
    private int numGamesPlayed;

    /**
     * Starts with no games played.
     */
    protected GameStatistics()
    {
        numGamesPlayed = 0;
    }

    /**
     * @return the number of completed games
     */
    public int getNumGamesPlayed()
    {
        return numGamesPlayed;
    }

    /**
     * @return a sentence describing the statistics so far
     */
    public abstract String getSummary();

    /**
     * Counts one more completed game.
     */
    protected void incrementGamesPlayed()
    {
        numGamesPlayed++;
    }

    /**
     * Words a count with a noun, e.g. "1 game" or "2 games".
     *
     * @param count the number
     * @param noun  the singular form of the noun
     * @return the count followed by the noun, made plural unless the count is 1
     */
    protected static String countOf(final int    count,
                                    final String noun)
    {
        if(count == 1)
        {
            return count + " " + noun;
        }

        return count + " " + noun + "s";
    }

    /**
     * Works out a total divided by a number of games. Whole results have no
     * decimals ("12"); other results have two ("14.25").
     *
     * @param total    the total over all games
     * @param numGames the number of games
     * @return the average as text
     */
    protected static String formatAverage(final int total,
                                          final int numGames)
    {
        if(numGames <= 0)
        {
            return "0";
        }

        if(total % numGames == 0)
        {
            return String.valueOf(total / numGames);
        }

        return String.format("%.2f", (double) total / numGames);
    }
}
