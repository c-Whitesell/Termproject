import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Every passive upgrade that rewards can offer.
 *
 * Most passives can be taken more than once. The two synergy passives can
 * only be taken once each; they reward combining abilities rather than
 * just raising numbers:
 * - Kindling: more critical chance against a burning boss (pairs with
 *   abilities that burn)
 * - Momentum: critical hits take time off oGCD cooldowns (pairs with crit
 *   chance). It only shortens cooldowns and never triggers new hits, so it
 *   cannot set off an endless chain.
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
        passives.add(new Passive("kindling", "Kindling",
                                 "+25% critical chance against a burning boss.", true,
                                 stats -> stats.addCritChanceVsBurning(0.25)));
        passives.add(new Passive("momentum", "Momentum",
                                 "Critical hits take 0.5 s off your oGCD cooldowns.", true,
                                 stats -> stats.addCritCooldownRefund(0.5)));

        return passives;
    }
}
