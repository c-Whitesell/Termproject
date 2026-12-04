package ca.bcit.comp2522.termproject.mygame.progression;

/**
 * The main purpose of an ability. Categories describe an ability; they do
 * not limit what its evolutions can do (a damage ability may evolve to heal).
 *
 * @author Connor Whitesell
 * @version 1.0
 */
public enum AbilityCategory
{
    /**
     * Hurts the boss.
     */
    DAMAGE("Damage"),

    /**
     * Protects the player.
     */
    DEFENSE("Defense"),

    /**
     * Moves the player.
     */
    MOBILITY("Mobility"),

    /**
     * Restores the player's health.
     */
    HEALING("Healing"),

    /**
     * Helps in other ways, e.g. weakening the boss.
     */
    UTILITY("Utility");

    private final String label;

    AbilityCategory(final String label)
    {
        this.label = label;
    }

    /**
     * @return the name shown in menus
     */
    public String getLabel()
    {
        return label;
    }
}
