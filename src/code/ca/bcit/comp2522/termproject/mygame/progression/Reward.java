package ca.bcit.comp2522.termproject.mygame.progression;

/**
 * Something the player can choose after defeating a boss. Every kind of
 * reward (a new ability, a level-up, an evolution, a passive) is shown and
 * applied the same way, so the intermission screen does not need to know
 * which kind it is dealing with.
 *
 * @author Connor Whitesell
 * @version 1.0
 */
public abstract class Reward
{
    /**
     * @return the reward's headline, e.g. "Arcane Bolt: Level 2"
     */
    public abstract String getTitle();

    /**
     * @return what kind of reward it is, e.g. "Level up"
     */
    public abstract String getKind();

    /**
     * @return what the reward does
     */
    public abstract String getDescription();

    /**
     * Gives the reward to the run.
     *
     * @param run the current run
     */
    public abstract void applyTo(final RunState run);
}
