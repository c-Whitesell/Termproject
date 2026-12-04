package ca.bcit.comp2522.termproject.numbergame;

/**
 * Cumulative statistics over all the NumberGame games played in one session.
 *
 * @author Connor Whitesell
 * @version 1.0
 */
public class NumberGameStatistics extends GameStatistics
{
    private int numWon;
    private int numLost;
    private int numSuccessfulPlacements;

    /**
     * Records a finished game.
     *
     * @param won            true if all of the numbers were placed
     * @param numPlacements  how many numbers were successfully placed in the game
     */
    public void recordGame(final boolean won,
                           final int     numPlacements)
    {
        incrementGamesPlayed();

        if(won)
        {
            numWon++;
        }
        else
        {
            numLost++;
        }

        numSuccessfulPlacements += numPlacements;
    }

    @Override
    public String getSummary()
    {
        final int    numGames;
        final String games;
        final String results;

        numGames = getNumGamesPlayed();

        if(numGames == 0)
        {
            return "You have not finished any games yet.";
        }

        games = "out of " + countOf(numGames, "game");

        if(numLost == 0)
        {
            results = "You won " + numWon + " " + games;
        }
        else if(numWon == 0)
        {
            results = "You lost " + numLost + " " + games;
        }
        else
        {
            results = "You won " + numWon + " " + games +
                      " and you lost " + numLost + " " + games;
        }

        return results + ", with " +
               countOf(numSuccessfulPlacements, "successful placement") +
               ", an average of " +
               formatAverage(numSuccessfulPlacements, numGames) + " per game.";
    }
}
