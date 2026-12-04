package ca.bcit.comp2522.termproject.mygame.progression;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Everything that can be unlocked permanently, and what a new player starts
 * with. Unlocks add options (new abilities, an extra reroll) rather than
 * raw power, so later runs stay challenging.
 *
 * @author Connor Whitesell
 * @version 1.0
 */
public final class UnlockCatalog
{
    /**
     * Id of the unlock that gives one extra reroll per run.
     */
    public static final String EXTRA_REROLL = "extra_reroll";

    private UnlockCatalog()
    {
    }

    /**
     * @return a new list of everything that can be bought
     */
    public static List<Unlock> getAll()
    {
        final List<Unlock> unlocks;

        unlocks = new ArrayList<>();

        unlocks.add(new Unlock(AbilityLibrary.SHATTER, "Shatter",
                               "Ability: a blast around you that leaves the boss vulnerable.", 40));
        unlocks.add(new Unlock(AbilityLibrary.PHASE_STEP, "Phase Step",
                               "Ability: a short teleport towards the mouse.", 40));
        unlocks.add(new Unlock(EXTRA_REROLL, "Fortune",
                               "One extra reward reroll in every run.", 60));

        return unlocks;
    }

    /**
     * @return a new set of what every player has unlocked from the start:
     *         the starting abilities plus Flame Wave and Second Wind
     */
    public static Set<String> getDefaultUnlocks()
    {
        final Set<String> unlocks;

        unlocks = new LinkedHashSet<>(AbilityLibrary.getStartingLoadout());
        unlocks.add(AbilityLibrary.FLAME_WAVE);
        unlocks.add(AbilityLibrary.SECOND_WIND);

        return unlocks;
    }
}
