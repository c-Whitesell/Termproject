import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

/**
 * A boss: a combatant with a list of attacks that it uses one after another.
 *
 * Four ideas are kept apart, so that big or odd-shaped bosses can be added
 * later:
 * - position:      where the boss is
 * - hitbox:        the circle the player's attacks must touch
 * - attack origin: where its attacks come from
 * - visual size:   how big it is drawn (may be bigger than its hitbox)
 * For this first boss they all share the same centre.
 *
 * @author Connor Whitesell
 * @version 1.0
 */
public class Boss extends Combatant
{
    private final String                 name;
    private final double                 visualRadius;
    private final List<AttackDefinition> attacks;
    private double                       secondsUntilNextAttack;
    private AttackDefinition             lastAttack;

    /**
     * Builds a boss at full health.
     *
     * @param name          the boss's name
     * @param position      where the boss stands
     * @param hitboxRadius  the radius of its hitbox
     * @param visualRadius  the radius it is drawn at
     * @param maxHealth     its maximum hit points
     * @param attacks       the attacks it can use
     * @param openingDelay  seconds before its first attack
     * @throws IllegalArgumentException if name is null or attacks is null or empty
     */
    public Boss(final String                 name,
                final Vector2                position,
                final double                 hitboxRadius,
                final double                 visualRadius,
                final double                 maxHealth,
                final List<AttackDefinition> attacks,
                final double                 openingDelay)
    {
        super(position, hitboxRadius, maxHealth);

        if(name == null || attacks == null || attacks.isEmpty())
        {
            throw new IllegalArgumentException("A boss needs a name and at least one attack");
        }

        this.name                   = name;
        this.visualRadius           = visualRadius;
        this.attacks                = new ArrayList<>(attacks);
        this.secondsUntilNextAttack = openingDelay;
        this.lastAttack             = null;
    }

    /**
     * Moves the boss forward by one update. When it has recovered from its
     * last attack, it starts the next one.
     *
     * @param seconds the length of the update
     * @param world   the current encounter
     */
    public void update(final double    seconds,
                       final GameWorld world)
    {
        secondsUntilNextAttack -= seconds;

        if(secondsUntilNextAttack <= 0.0)
        {
            final AttackDefinition next;

            next = chooseNextAttack(world.getRandom());

            world.startAttack(next);
            lastAttack             = next;
            secondsUntilNextAttack = next.getWindupSeconds() + next.getRecoverySeconds();
        }
    }

    /**
     * @return where the boss's attacks come from
     */
    public Vector2 getAttackOrigin()
    {
        return getPosition();
    }

    /**
     * @return the boss's name
     */
    public String getName()
    {
        return name;
    }

    /**
     * @return the radius the boss is drawn at
     */
    public double getVisualRadius()
    {
        return visualRadius;
    }

    // a random attack, but never the same one twice in a row
    private AttackDefinition chooseNextAttack(final Random random)
    {
        final List<AttackDefinition> choices;

        choices = attacks.stream()
                         .filter(attack -> attack != lastAttack)
                         .collect(Collectors.toList());

        if(choices.isEmpty())
        {
            // only one attack exists, so it has to repeat
            return attacks.get(0);
        }

        return choices.get(random.nextInt(choices.size()));
    }
}
