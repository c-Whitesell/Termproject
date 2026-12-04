package ca.bcit.comp2522.termproject.mygame.progression;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Every passive upgrade that rewards can offer.
 *
 * Most passives can be taken more than once. The synergy passives can only
 * be taken once each; they reward combining pieces rather than just raising
 * numbers, and several of them set each other off:
 * - Kindling:        more critical chance against a burning boss
 * - Momentum:        critical hits take time off oGCD cooldowns
 * - Arc Surge:       critical hits fire bonus bolts at the boss
 * - Volatile Rounds: projectiles explode where they hit
 * - Combustion:      critical hits on a burning boss detonate the burn
 * - Chain Reaction:  explosions may set off more explosions (only offered
 *                    once the run has Volatile Rounds)
 * A crit can fire bolts that explode, and explosions can crit again. Every
 * triggered hit is one link deeper in the chain, and GameWorld stops a chain
 * at GameConfig.MAX_CHAIN_DEPTH, so chains are always finite.
 *
 * @author Connor Whitesell
 * @version 1.0
 */
public final class PassiveLibrary
{
    /**
     * Id of the passive that adds maximum health; RunState also heals the
     * player by the same amount when it is taken.
     */
    public static final String VITALITY = "vitality";

    /**
     * Extra maximum health given by Vitality.
     */
    public static final double VITALITY_HEALTH = 20.0;

    /**
     * Id of the Kindling synergy.
     */
    public static final String KINDLING = "kindling";

    /**
     * Id of the Momentum synergy.
     */
    public static final String MOMENTUM = "momentum";

    /**
     * Id of the Arc Surge synergy.
     */
    public static final String ARC_SURGE = "arc_surge";

    /**
     * Id of the Volatile Rounds synergy.
     */
    public static final String VOLATILE = "volatile_rounds";

    /**
     * Id of the Combustion synergy.
     */
    public static final String COMBUSTION = "combustion";

    /**
     * Id of the Chain Reaction synergy.
     */
    public static final String CHAIN_REACTION = "chain_reaction";

    private static final List<String> STARTING_BONUS_IDS = List.of(VITALITY, "focus", "haste");

    private PassiveLibrary()
    {
    }

    /**
     * @return the passives a run may start with (chosen on the preparation screen)
     */
    public static List<Passive> getStartingBonuses()
    {
        return getAll().stream()
                       .filter(passive -> STARTING_BONUS_IDS.contains(passive.getId()))
                       .collect(Collectors.toList());
    }

    /**
     * @return a new list of every passive
     */
    public static List<Passive> getAll()
    {
        final List<Passive> passives;

        passives = new ArrayList<>();

        passives.add(new Passive(VITALITY, "Vitality", "+20 maximum health.", false,
                                 stats -> stats.addMaxHealth(VITALITY_HEALTH)));
        passives.add(new Passive("might", "Might", "+12% damage.", false,
                                 stats -> stats.addDamage(0.12)));
        passives.add(new Passive("focus", "Sharpened Focus", "+8% critical chance.", false,
                                 stats -> stats.addCritChance(0.08)));
        passives.add(new Passive("precision", "Deadly Precision", "+30% critical damage.", false,
                                 stats -> stats.addCritDamage(0.30)));
        passives.add(new Passive("haste", "Haste", "Global cooldown 10% shorter.", false,
                                 stats -> stats.reduceGcd(0.10)));
        passives.add(new Passive("efficiency", "Efficiency", "oGCD cooldowns 15% shorter.", false,
                                 stats -> stats.reduceCooldowns(0.15)));
        passives.add(new Passive("bloodthirst", "Bloodthirst", "Heal for 4% of damage dealt.", false,
                                 stats -> stats.addLifesteal(0.04)));
        passives.add(new Passive("iron_skin", "Iron Skin", "Take 10% less damage.", false,
                                 stats -> stats.addDamageReduction(0.10)));
        passives.add(new Passive(KINDLING, "Kindling",
                                 "+25% critical chance against a burning boss.", true,
                                 stats -> stats.addCritChanceVsBurning(0.25)));
        passives.add(new Passive(MOMENTUM, "Momentum",
                                 "Critical hits take 0.5 s off your oGCD cooldowns.", true,
                                 stats -> stats.addCritCooldownRefund(0.5)));
        passives.add(new Passive(ARC_SURGE, "Arc Surge",
                                 "Critical hits fire 2 bonus bolts at the boss.", true,
                                 stats -> stats.addCritBonusBolts(2)));
        passives.add(new Passive(VOLATILE, "Volatile Rounds",
                                 "Projectiles explode where they hit for 50% of their damage.", true,
                                 stats -> stats.addExplosionShare(0.5)));
        passives.add(new Passive(COMBUSTION, "Combustion",
                                 "Critical hits on a burning boss detonate the burn for 4x its damage per second.",
                                 true, stats -> stats.addCombustion(4.0)));
        passives.add(new Passive(CHAIN_REACTION, "Chain Reaction",
                                 "Explosions have a 40% chance to set off another explosion.", true,
                                 stats -> stats.addChainReaction(0.4), VOLATILE));

        return passives;
    }
}
