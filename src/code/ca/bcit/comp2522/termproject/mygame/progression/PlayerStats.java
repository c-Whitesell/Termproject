package ca.bcit.comp2522.termproject.mygame.progression;

/**
 * The player's numbers for one run: health bonus, damage, critical hits,
 * speed, cooldowns, sustain, and the triggers that chain hits together
 * (bonus bolts, explosions, combustion). Passive upgrades change them; they
 * are thrown away when the run ends.
 *
 * @author Connor Whitesell
 * @version 1.0
 */
public class PlayerStats
{
    private static final double BASE_CRIT_CHANCE      = 0.05;
    private static final double BASE_CRIT_DAMAGE      = 1.5;
    private static final double MAX_DAMAGE_REDUCTION  = 0.5;
    private static final double MIN_SPEED_MULTIPLIER  = 0.4;

    private double maxHealthBonus;
    private double damageMultiplier;
    private double critChance;
    private double critDamage;
    private double gcdMultiplier;
    private double cooldownMultiplier;
    private double lifesteal;
    private double damageReduction;
    private double critCooldownRefund;
    private double critChanceVsBurning;
    private int    critBonusBolts;
    private double explosionShare;
    private double combustionMultiplier;
    private double chainReactionChance;

    /**
     * Starts with the base values of a new run.
     */
    public PlayerStats()
    {
        maxHealthBonus      = 0.0;
        damageMultiplier    = 1.0;
        critChance          = BASE_CRIT_CHANCE;
        critDamage          = BASE_CRIT_DAMAGE;
        gcdMultiplier       = 1.0;
        cooldownMultiplier  = 1.0;
        lifesteal           = 0.0;
        damageReduction     = 0.0;
        critCooldownRefund  = 0.0;
        critChanceVsBurning = 0.0;
        critBonusBolts       = 0;
        explosionShare       = 0.0;
        combustionMultiplier = 0.0;
        chainReactionChance  = 0.0;
    }

    /**
     * @param amount extra maximum health
     */
    public void addMaxHealth(final double amount)
    {
        maxHealthBonus += amount;
    }

    /**
     * @param share extra damage, e.g. 0.1 for +10%
     */
    public void addDamage(final double share)
    {
        damageMultiplier += share;
    }

    /**
     * @param share extra critical chance, e.g. 0.08 for +8%
     */
    public void addCritChance(final double share)
    {
        critChance += share;
    }

    /**
     * @param share extra critical damage, e.g. 0.3 for +30%
     */
    public void addCritDamage(final double share)
    {
        critDamage += share;
    }

    /**
     * @param share how much shorter the global cooldown gets, e.g. 0.1 for 10%
     */
    public void reduceGcd(final double share)
    {
        gcdMultiplier = Math.max(MIN_SPEED_MULTIPLIER, gcdMultiplier * (1.0 - share));
    }

    /**
     * @param share how much shorter oGCD cooldowns get, e.g. 0.15 for 15%
     */
    public void reduceCooldowns(final double share)
    {
        cooldownMultiplier = Math.max(MIN_SPEED_MULTIPLIER, cooldownMultiplier * (1.0 - share));
    }

    /**
     * @param share extra share of damage dealt returned as health
     */
    public void addLifesteal(final double share)
    {
        lifesteal += share;
    }

    /**
     * @param share extra share of incoming damage ignored; capped at 50%
     */
    public void addDamageReduction(final double share)
    {
        damageReduction = Math.min(MAX_DAMAGE_REDUCTION, damageReduction + share);
    }

    /**
     * @param seconds extra seconds taken off oGCD cooldowns by each critical hit
     */
    public void addCritCooldownRefund(final double seconds)
    {
        critCooldownRefund += seconds;
    }

    /**
     * @param share extra critical chance against a burning boss
     */
    public void addCritChanceVsBurning(final double share)
    {
        critChanceVsBurning += share;
    }

    /**
     * @param bolts extra bolts fired at the boss by each critical hit
     */
    public void addCritBonusBolts(final int bolts)
    {
        critBonusBolts += bolts;
    }

    /**
     * @param share extra share of a projectile's damage dealt again as an
     *              explosion where it hits
     */
    public void addExplosionShare(final double share)
    {
        explosionShare += share;
    }

    /**
     * @param multiplier extra burst damage when a critical hit lands on a
     *                   burning boss, as a multiple of the burn's damage per second
     */
    public void addCombustion(final double multiplier)
    {
        combustionMultiplier += multiplier;
    }

    /**
     * @param chance extra chance that an explosion sets off another one; at most 1
     */
    public void addChainReaction(final double chance)
    {
        chainReactionChance = Math.min(1.0, chainReactionChance + chance);
    }

    /**
     * @return extra bolts fired at the boss by each critical hit
     */
    public int getCritBonusBolts()
    {
        return critBonusBolts;
    }

    /**
     * @return the share of a projectile's damage dealt again as an explosion
     */
    public double getExplosionShare()
    {
        return explosionShare;
    }

    /**
     * @return combustion damage, as a multiple of the burn's damage per second
     */
    public double getCombustionMultiplier()
    {
        return combustionMultiplier;
    }

    /**
     * @return the chance that an explosion sets off another one
     */
    public double getChainReactionChance()
    {
        return chainReactionChance;
    }

    /**
     * @return extra maximum health
     */
    public double getMaxHealthBonus()
    {
        return maxHealthBonus;
    }

    /**
     * @return what all damage dealt is multiplied by
     */
    public double getDamageMultiplier()
    {
        return damageMultiplier;
    }

    /**
     * @return the base chance of a critical hit
     */
    public double getCritChance()
    {
        return critChance;
    }

    /**
     * @return what critical hits are multiplied by
     */
    public double getCritDamage()
    {
        return critDamage;
    }

    /**
     * @return what the global cooldown is multiplied by
     */
    public double getGcdMultiplier()
    {
        return gcdMultiplier;
    }

    /**
     * @return what oGCD cooldowns are multiplied by
     */
    public double getCooldownMultiplier()
    {
        return cooldownMultiplier;
    }

    /**
     * @return the share of damage dealt returned as health
     */
    public double getLifesteal()
    {
        return lifesteal;
    }

    /**
     * @return the share of incoming damage ignored
     */
    public double getDamageReduction()
    {
        return damageReduction;
    }

    /**
     * @return seconds taken off oGCD cooldowns by each critical hit
     */
    public double getCritCooldownRefund()
    {
        return critCooldownRefund;
    }

    /**
     * @return extra critical chance against a burning boss
     */
    public double getCritChanceVsBurning()
    {
        return critChanceVsBurning;
    }
}
