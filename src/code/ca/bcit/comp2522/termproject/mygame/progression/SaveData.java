package ca.bcit.comp2522.termproject.mygame.progression;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Progress that lasts between runs: Embers, permanent unlocks, a few
 * records, and the player's settings. This class only holds the data and
 * its rules; SaveFile reads and writes it.
 *
 * @author Connor Whitesell
 * @version 1.0
 */
public class SaveData
{
    /**
     * The volume of a new player, from 0 to 100.
     */
    public static final int DEFAULT_VOLUME = 70;

    private static final int MAX_VOLUME = 100;

    private final Set<String> unlocks;
    private int               embers;
    private int               runsPlayed;
    private int               bestBossesDefeated;
    private int               gauntletsCompleted;
    private int               volume;
    private boolean           fullscreen;
    private boolean           showDamageNumbers;

    /**
     * Builds save data.
     *
     * @param embers             Embers available to spend
     * @param unlocks            ids of everything unlocked
     * @param runsPlayed         runs finished so far
     * @param bestBossesDefeated the most bosses defeated in one run
     * @param gauntletsCompleted how many times every boss was defeated
     * @throws IllegalArgumentException if unlocks is null or a number is negative
     */
    public SaveData(final int         embers,
                    final Set<String> unlocks,
                    final int         runsPlayed,
                    final int         bestBossesDefeated,
                    final int         gauntletsCompleted)
    {
        if(unlocks == null || embers < 0 || runsPlayed < 0 ||
           bestBossesDefeated < 0 || gauntletsCompleted < 0)
        {
            throw new IllegalArgumentException("Save data must not be negative or missing");
        }

        this.embers             = embers;
        this.unlocks            = new LinkedHashSet<>(unlocks);
        this.runsPlayed         = runsPlayed;
        this.bestBossesDefeated = bestBossesDefeated;
        this.gauntletsCompleted = gauntletsCompleted;
        this.volume             = DEFAULT_VOLUME;
        this.fullscreen         = false;
        this.showDamageNumbers  = true;
    }

    /**
     * @return the progress of a brand new player
     */
    public static SaveData createNew()
    {
        return new SaveData(0, UnlockCatalog.getDefaultUnlocks(), 0, 0, 0);
    }

    /**
     * @param amount Embers to add
     */
    public void addEmbers(final int amount)
    {
        embers += amount;
    }

    /**
     * Buys an unlock if it is not owned yet and there are enough Embers.
     *
     * @param unlock the unlock to buy
     * @return true if it was bought
     */
    public boolean purchase(final Unlock unlock)
    {
        if(isUnlocked(unlock.getId()) || embers < unlock.getCost())
        {
            return false;
        }

        embers -= unlock.getCost();
        unlocks.add(unlock.getId());

        return true;
    }

    /**
     * Records a finished run.
     *
     * @param bossesDefeated bosses defeated in the run
     * @param completed      true if every boss was defeated
     */
    public void recordRun(final int     bossesDefeated,
                          final boolean completed)
    {
        runsPlayed++;
        bestBossesDefeated = Math.max(bestBossesDefeated, bossesDefeated);

        if(completed)
        {
            gauntletsCompleted++;
        }
    }

    /**
     * @param id an unlock id
     * @return true if it is unlocked
     */
    public boolean isUnlocked(final String id)
    {
        return unlocks.contains(id);
    }

    /**
     * @param newVolume the sound volume, from 0 to 100 (values outside are clamped)
     */
    public void setVolume(final int newVolume)
    {
        volume = Math.max(0, Math.min(MAX_VOLUME, newVolume));
    }

    /**
     * @param isFullscreen true to play in fullscreen
     */
    public void setFullscreen(final boolean isFullscreen)
    {
        fullscreen = isFullscreen;
    }

    /**
     * @param show true to show damage numbers over the arena
     */
    public void setShowDamageNumbers(final boolean show)
    {
        showDamageNumbers = show;
    }

    /**
     * @return the sound volume, from 0 to 100
     */
    public int getVolume()
    {
        return volume;
    }

    /**
     * @return true to play in fullscreen
     */
    public boolean isFullscreen()
    {
        return fullscreen;
    }

    /**
     * @return true to show damage numbers over the arena
     */
    public boolean isShowDamageNumbers()
    {
        return showDamageNumbers;
    }

    /**
     * @return Embers available to spend
     */
    public int getEmbers()
    {
        return embers;
    }

    /**
     * @return ids of everything unlocked (read-only)
     */
    public Set<String> getUnlocks()
    {
        return Collections.unmodifiableSet(unlocks);
    }

    /**
     * @return runs finished so far
     */
    public int getRunsPlayed()
    {
        return runsPlayed;
    }

    /**
     * @return the most bosses defeated in one run
     */
    public int getBestBossesDefeated()
    {
        return bestBossesDefeated;
    }

    /**
     * @return how many times every boss was defeated
     */
    public int getGauntletsCompleted()
    {
        return gauntletsCompleted;
    }
}
