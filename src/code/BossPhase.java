import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * One phase of a boss fight: when it starts, which attacks the boss picks
 * from, and which combinations of attacks it may use at the same time.
 *
 * @author Connor Whitesell
 * @version 1.0
 */
public class BossPhase
{
    private final String                       name;
    private final double                       healthThreshold;
    private final List<AttackDefinition>       attacks;
    private final List<List<AttackDefinition>> combos;
    private final double                       comboChance;

    /**
     * Builds a phase.
     *
     * @param name            the phase's name, shown when it begins
     * @param healthThreshold the phase starts once the boss's health falls to
     *                        this share of its maximum (1.0 for the first phase)
     * @param attacks         the attacks used one at a time
     * @param combos          groups of attacks used together (may be empty)
     * @param comboChance     how often a combo is used instead of a single
     *                        attack, from 0.0 to 1.0
     * @throws IllegalArgumentException if a value is null, there are no attacks,
     *                                  or a number is out of range
     */
    public BossPhase(final String                       name,
                     final double                       healthThreshold,
                     final List<AttackDefinition>       attacks,
                     final List<List<AttackDefinition>> combos,
                     final double                       comboChance)
    {
        if(name == null || attacks == null || attacks.isEmpty() || combos == null)
        {
            throw new IllegalArgumentException("A phase needs a name and at least one attack");
        }

        if(healthThreshold <= 0.0 || healthThreshold > 1.0 || comboChance < 0.0 || comboChance > 1.0)
        {
            throw new IllegalArgumentException("The health threshold and combo chance of " +
                                               name + " are out of range");
        }

        this.name            = name;
        this.healthThreshold = healthThreshold;
        this.attacks         = new ArrayList<>(attacks);
        this.combos          = new ArrayList<>(combos);
        this.comboChance     = comboChance;
    }

    /**
     * @return the phase's name
     */
    public String getName()
    {
        return name;
    }

    /**
     * @return the share of maximum health at which the phase starts
     */
    public double getHealthThreshold()
    {
        return healthThreshold;
    }

    /**
     * @return the attacks used one at a time (read-only)
     */
    public List<AttackDefinition> getAttacks()
    {
        return Collections.unmodifiableList(attacks);
    }

    /**
     * @return the groups of attacks used together (read-only)
     */
    public List<List<AttackDefinition>> getCombos()
    {
        return Collections.unmodifiableList(combos);
    }

    /**
     * @return how often a combo is used instead of a single attack
     */
    public double getComboChance()
    {
        return comboChance;
    }
}
