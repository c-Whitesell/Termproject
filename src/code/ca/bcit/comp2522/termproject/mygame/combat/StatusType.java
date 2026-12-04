package ca.bcit.comp2522.termproject.mygame.combat;

/**
 * The kinds of status effect, and what their strength means.
 *
 * @author Connor Whitesell
 * @version 1.0
 */
public enum StatusType
{
    /**
     * Damage over time. Strength is damage per second.
     */
    BURN("Burn"),

    /**
     * Takes more damage. Strength is the extra share, e.g. 0.25 = +25%.
     */
    VULNERABLE("Vulnerable"),

    /**
     * Moves more slowly. Strength is the share of speed lost, e.g. 0.4 = 40% slower.
     */
    SLOW("Slow");

    private final String label;

    StatusType(final String label)
    {
        this.label = label;
    }

    /**
     * @return the name shown on the HUD
     */
    public String getLabel()
    {
        return label;
    }
}
