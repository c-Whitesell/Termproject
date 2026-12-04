package ca.bcit.comp2522.termproject.mygame.progression;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import ca.bcit.comp2522.termproject.mygame.combat.EncounterState;
import ca.bcit.comp2522.termproject.mygame.combat.GameWorld;
import ca.bcit.comp2522.termproject.mygame.combat.Player;
import ca.bcit.comp2522.termproject.mygame.engine.GameConfig;
import ca.bcit.comp2522.termproject.mygame.engine.Vector2;

/**
 * Everything that belongs to one run and is lost when it ends: the owned
 * abilities and their loadout, the player's stats and passives, health
 * carried between bosses, rerolls, and the run's statistics.
 *
 * This class only holds the rules of a run. It has no screens and does no
 * saving; GameSession shows it and SaveFile stores what lasts between runs.
 *
 * @author Connor Whitesell
 * @version 1.0
 */
public class RunState
{
    /* share of maximum health restored after each boss */
    private static final double BETWEEN_BOSS_HEAL_SHARE = 0.4;

    private final List<Ability> ownedAbilities;
    private final AbilityBar    loadout;
    private final PlayerStats   stats;
    private final List<Passive> passives;
    private final Set<String>   availableAbilityIds;
    private double              playerHealth;
    private double              lastHealing;
    private int                 bossesDefeated;
    private int                 rerollsLeft;
    private int                 embersEarned;
    private double              secondsPlayed;
    private double              damageDealt;
    private double              damageTaken;

    /**
     * Starts a run with the standard starting abilities, no starting bonus
     * and full health.
     *
     * @param unlockedAbilityIds the abilities rewards may offer
     * @param rerolls            how many times the reward choices can be rerolled
     */
    public RunState(final Collection<String> unlockedAbilityIds,
                    final int                rerolls)
    {
        this(unlockedAbilityIds, rerolls, AbilityLibrary.getStartingLoadout(), null);
    }

    /**
     * Starts a run with a chosen loadout and starting bonus, at full health.
     *
     * @param unlockedAbilityIds the abilities rewards may offer
     * @param rerolls            how many times the reward choices can be rerolled
     * @param loadoutIds         the ability id for each slot, in order; null
     *                           (or a shorter list) leaves a slot empty
     * @param startingBonus      a passive to start with, or null for none
     * @throws IllegalArgumentException if unlockedAbilityIds is null, there
     *                                  are more ids than slots, no ability at
     *                                  all, or the same ability twice
     */
    public RunState(final Collection<String> unlockedAbilityIds,
                    final int                rerolls,
                    final List<String>       loadoutIds,
                    final Passive            startingBonus)
    {
        if(unlockedAbilityIds == null)
        {
            throw new IllegalArgumentException("The unlocked ability ids must not be null");
        }

        validateLoadout(loadoutIds);

        ownedAbilities      = new ArrayList<>();
        loadout             = new AbilityBar(GameConfig.GCD_SECONDS, GameConfig.GCD_QUEUE_WINDOW_SECONDS);
        stats               = new PlayerStats();
        passives            = new ArrayList<>();
        availableAbilityIds = new LinkedHashSet<>(unlockedAbilityIds);

        for(int slot = 0; slot < loadoutIds.size(); slot++)
        {
            if(loadoutIds.get(slot) != null)
            {
                final Ability ability;

                ability = AbilityLibrary.create(loadoutIds.get(slot));
                ownedAbilities.add(ability);
                loadout.equip(slot, ability);
            }
        }

        playerHealth   = getMaxHealth();
        lastHealing    = 0.0;
        bossesDefeated = 0;
        rerollsLeft    = rerolls;
        embersEarned   = 0;
        secondsPlayed  = 0.0;
        damageDealt    = 0.0;
        damageTaken    = 0.0;

        if(startingBonus != null)
        {
            addPassive(startingBonus);
        }
    }

    private static void validateLoadout(final List<String> loadoutIds)
    {
        final List<String> chosen;

        if(loadoutIds == null || loadoutIds.size() > AbilityBar.NUM_SLOTS)
        {
            throw new IllegalArgumentException("A loadout has at most " + AbilityBar.NUM_SLOTS + " abilities");
        }

        chosen = loadoutIds.stream()
                           .filter(id -> id != null)
                           .collect(Collectors.toList());

        if(chosen.isEmpty())
        {
            throw new IllegalArgumentException("A run needs at least one ability");
        }

        if(chosen.stream().distinct().count() != chosen.size())
        {
            throw new IllegalArgumentException("An ability cannot be in the loadout twice");
        }
    }

    /**
     * Builds the player for the next fight, with this run's loadout, stats
     * and current health, and every cooldown ready.
     *
     * @param position where the player starts
     * @return the player
     */
    public Player createPlayer(final Vector2 position)
    {
        final Player player;

        loadout.applyStats(stats);
        loadout.resetCooldowns();

        player = new Player(position, loadout, stats);
        player.getHealth().damage(player.getHealth().getMaximum() - playerHealth);

        return player;
    }

    /**
     * Takes the results of a finished fight into the run. After a victory
     * the player keeps their health and recovers part of it.
     *
     * @param world the finished encounter
     */
    public void recordEncounter(final GameWorld world)
    {
        secondsPlayed += world.getElapsedSeconds();
        damageDealt   += world.getDamageDealt();
        damageTaken   += world.getDamageTaken();

        if(world.getState() == EncounterState.BOSS_DEFEATED)
        {
            final double remaining;

            bossesDefeated++;
            remaining    = world.getPlayer().getHealth().getCurrent();
            playerHealth = Math.min(getMaxHealth(), remaining + getMaxHealth() * BETWEEN_BOSS_HEAL_SHARE);
            lastHealing  = playerHealth - remaining;
        }
        else
        {
            playerHealth = 0.0;
            lastHealing  = 0.0;
        }
    }

    /**
     * Takes a failed milestone attempt into the run. Only the statistics
     * change: the player's health, build and rerolls stay as they were, so
     * the next attempt starts exactly like this one did.
     *
     * @param world the failed attempt
     */
    public void recordFailedAttempt(final GameWorld world)
    {
        secondsPlayed += world.getElapsedSeconds();
        damageDealt   += world.getDamageDealt();
        damageTaken   += world.getDamageTaken();
    }

    /**
     * Adds an ability to the run without equipping it.
     *
     * @param ability the new ability
     */
    public void addAbility(final Ability ability)
    {
        ownedAbilities.add(ability);
    }

    /**
     * Puts an owned ability in a slot. If it is already in another slot, the
     * two slots swap, so an ability is never equipped twice.
     *
     * @param slot    the slot, from 0 to 5
     * @param ability an owned ability, or null to empty the slot
     * @throws IllegalArgumentException if the ability is not owned by the run
     */
    public void equip(final int     slot,
                      final Ability ability)
    {
        final int     currentSlot;
        final Ability replaced;

        if(ability != null && !ownedAbilities.contains(ability))
        {
            throw new IllegalArgumentException(ability.getName() + " is not owned by this run");
        }

        replaced    = loadout.getAbility(slot);
        currentSlot = loadout.findSlot(ability);

        if(ability != null && currentSlot >= 0)
        {
            loadout.equip(currentSlot, replaced);
        }

        loadout.equip(slot, ability);
    }

    /**
     * Gives the run a passive. If it raises maximum health, current health
     * rises by the same amount.
     *
     * @param passive the passive
     */
    public void addPassive(final Passive passive)
    {
        final double maxBefore;

        maxBefore = getMaxHealth();

        passives.add(passive);
        passive.applyTo(stats);

        playerHealth += getMaxHealth() - maxBefore;
    }

    /**
     * Uses up one reroll.
     *
     * @throws IllegalStateException if none are left
     */
    public void useReroll()
    {
        if(rerollsLeft <= 0)
        {
            throw new IllegalStateException("No rerolls are left");
        }

        rerollsLeft--;
    }

    /**
     * @param embers Embers earned during this run
     */
    public void addEmbers(final int embers)
    {
        embersEarned += embers;
    }

    /**
     * @param abilityId an ability id
     * @return true if the run owns that ability
     */
    public boolean owns(final String abilityId)
    {
        return ownedAbilities.stream().anyMatch(ability -> ability.getId().equals(abilityId));
    }

    /**
     * @param passiveId a passive id
     * @return true if the run has taken that passive
     */
    public boolean hasPassive(final String passiveId)
    {
        return passives.stream().anyMatch(passive -> passive.getId().equals(passiveId));
    }

    /**
     * @return the player's maximum health, including bonuses
     */
    public double getMaxHealth()
    {
        return GameConfig.PLAYER_MAX_HEALTH + stats.getMaxHealthBonus();
    }

    /**
     * @return the owned abilities, in the order they were gained (read-only)
     */
    public List<Ability> getOwnedAbilities()
    {
        return Collections.unmodifiableList(ownedAbilities);
    }

    /**
     * @return the abilities rewards may offer (read-only)
     */
    public Set<String> getAvailableAbilityIds()
    {
        return Collections.unmodifiableSet(availableAbilityIds);
    }

    /**
     * @return the passives taken (read-only)
     */
    public List<Passive> getPassives()
    {
        return Collections.unmodifiableList(passives);
    }

    /**
     * @return the six equipped slots
     */
    public AbilityBar getLoadout()
    {
        return loadout;
    }

    /**
     * @return the player's stats for this run
     */
    public PlayerStats getStats()
    {
        return stats;
    }

    /**
     * @return the player's health going into the next fight
     */
    public double getPlayerHealth()
    {
        return playerHealth;
    }

    /**
     * @return the health restored after the last victory
     */
    public double getLastHealing()
    {
        return lastHealing;
    }

    /**
     * @return the bosses defeated so far
     */
    public int getBossesDefeated()
    {
        return bossesDefeated;
    }

    /**
     * @return the rerolls left
     */
    public int getRerollsLeft()
    {
        return rerollsLeft;
    }

    /**
     * @return the Embers earned during this run
     */
    public int getEmbersEarned()
    {
        return embersEarned;
    }

    /**
     * @return seconds spent fighting during this run
     */
    public double getSecondsPlayed()
    {
        return secondsPlayed;
    }

    /**
     * @return damage dealt during this run
     */
    public double getDamageDealt()
    {
        return damageDealt;
    }

    /**
     * @return damage taken during this run
     */
    public double getDamageTaken()
    {
        return damageTaken;
    }
}
