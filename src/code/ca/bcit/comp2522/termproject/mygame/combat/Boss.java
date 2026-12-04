package ca.bcit.comp2522.termproject.mygame.combat;

import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

import ca.bcit.comp2522.termproject.mygame.attacks.AttackDefinition;
import ca.bcit.comp2522.termproject.mygame.attacks.BossDefinition;
import ca.bcit.comp2522.termproject.mygame.attacks.BossPhase;
import ca.bcit.comp2522.termproject.mygame.attacks.ScriptStep;
import ca.bcit.comp2522.termproject.mygame.engine.GameConfig;
import ca.bcit.comp2522.termproject.mygame.engine.Vector2;

/**
 * A boss in a fight, built from a BossDefinition.
 *
 * The boss works through its phases as it loses health. When its health
 * falls to the next phase's threshold, it pauses for a short transition,
 * during which it cannot be damaged, and then uses that phase's attacks.
 * In a random phase it either uses one attack (never the same one twice in
 * a row) or, sometimes, a combo of attacks at once. In a scripted phase it
 * runs the phase's steps in order and loops, so the phase is learnable.
 *
 * A boss can walk to a spot (MoveStep). Attacks centred on the boss then
 * come from wherever it is standing.
 *
 * Four ideas are kept apart, so that big or odd-shaped bosses can be added
 * later:
 * - position:      where the boss is
 * - hitbox:        the circle the player's attacks must touch
 * - attack origin: where its attacks come from
 * - visual size:   how big it is drawn (may be bigger than its hitbox)
 * For a boss standing in the middle they all share the same centre.
 *
 * @author Connor Whitesell
 * @version 1.0
 */
public class Boss extends Combatant
{
    /* a short pause after a phase transition before the first new attack */
    private static final double AFTER_TRANSITION_DELAY = 0.8;

    private final BossDefinition definition;
    private final Cooldown       transitionTimer;
    private int                  phaseIndex;
    private int                  scriptIndex;
    private double               secondsUntilNextAttack;
    private AttackDefinition     lastAttack;
    private Vector2              moveTarget;

    /**
     * Builds a boss at full health, in its first phase.
     *
     * @param definition the boss's description
     * @param position   where the boss stands
     * @throws IllegalArgumentException if a value is null
     */
    public Boss(final BossDefinition definition,
                final Vector2        position)
    {
        super(position, requireDefinition(definition).getHitboxRadius(), definition.getMaxHealth());

        this.definition             = definition;
        this.transitionTimer        = new Cooldown(GameConfig.PHASE_TRANSITION_SECONDS);
        this.phaseIndex             = 0;
        this.scriptIndex            = 0;
        this.secondsUntilNextAttack = definition.getOpeningDelay();
        this.lastAttack             = null;
        this.moveTarget             = null;
    }

    /*
     * Checks the definition before the superclass constructor uses it: a
     * call to super(...) must come first, so it cannot be checked in an if
     * statement beforehand.
     */
    private static BossDefinition requireDefinition(final BossDefinition definition)
    {
        if(definition == null)
        {
            throw new IllegalArgumentException("The boss definition must not be null");
        }

        return definition;
    }

    /**
     * Moves the boss forward by one update: finishes a phase transition,
     * starts one if a threshold has been reached, or starts the next attack
     * once the last one has been recovered from.
     *
     * @param seconds the length of the update
     * @param world   the current encounter
     */
    public void update(final double    seconds,
                       final GameWorld world)
    {
        walk(seconds);

        if(isTransitioning())
        {
            transitionTimer.update(seconds);

            if(!isTransitioning())
            {
                secondsUntilNextAttack = AFTER_TRANSITION_DELAY;
            }

            return;
        }

        if(hasReachedNextPhase())
        {
            phaseIndex++;
            transitionTimer.start();
            lastAttack  = null;
            scriptIndex = 0;
            return;
        }

        secondsUntilNextAttack -= seconds;

        if(secondsUntilNextAttack <= 0.0)
        {
            if(getCurrentPhase().isScripted())
            {
                runNextScriptStep(world);
            }
            else
            {
                startNextAttacks(world);
            }
        }
    }

    /**
     * Starts walking towards a spot.
     *
     * @param target where to go
     * @return how many seconds the walk will take
     */
    public double moveTo(final Vector2 target)
    {
        moveTarget = target;

        return getPosition().distanceTo(target) / definition.getMoveSpeed();
    }

    /**
     * @return true while the boss is walking somewhere
     */
    public boolean isMoving()
    {
        return moveTarget != null;
    }

    /**
     * {@inheritDoc}
     *
     * The boss takes no damage during a phase transition.
     */
    @Override
    public double takeDamage(final double amount)
    {
        if(isTransitioning())
        {
            return 0.0;
        }

        return super.takeDamage(amount);
    }

    /**
     * @return true during the pause between two phases
     */
    public boolean isTransitioning()
    {
        return !transitionTimer.isReady();
    }

    /**
     * @return how far through the current transition the boss is, from 0.0 to 1.0
     */
    public double getTransitionProgress()
    {
        return 1.0 - transitionTimer.getFractionRemaining();
    }

    /**
     * @return the phase the boss is in
     */
    public BossPhase getCurrentPhase()
    {
        return definition.getPhases().get(phaseIndex);
    }

    /**
     * @return the number of the current phase, starting at 1
     */
    public int getPhaseNumber()
    {
        return phaseIndex + 1;
    }

    /**
     * @return how many phases the boss has
     */
    public int getPhaseCount()
    {
        return definition.getPhases().size();
    }

    /**
     * @return where the boss's attacks come from
     */
    public Vector2 getAttackOrigin()
    {
        return getPosition();
    }

    /**
     * @return the boss's description
     */
    public BossDefinition getDefinition()
    {
        return definition;
    }

    /**
     * @return the boss's name
     */
    public String getName()
    {
        return definition.getName();
    }

    /**
     * @return the radius the boss is drawn at
     */
    public double getVisualRadius()
    {
        return definition.getVisualRadius();
    }

    /* steps towards the move target, stopping exactly on it */
    private void walk(final double seconds)
    {
        final Vector2 toTarget;
        final double  step;

        if(moveTarget == null)
        {
            return;
        }

        toTarget = moveTarget.subtract(getPosition());
        step     = definition.getMoveSpeed() * seconds;

        if(toTarget.length() <= step)
        {
            setPosition(moveTarget);
            moveTarget = null;
        }
        else
        {
            setPosition(getPosition().add(toTarget.normalize().multiply(step)));
        }
    }

    /* runs the next step of a scripted phase, going back to the top at the end */
    private void runNextScriptStep(final GameWorld world)
    {
        final List<ScriptStep> script;
        final ScriptStep       step;

        script      = getCurrentPhase().getScript();
        step        = script.get(scriptIndex);
        scriptIndex = (scriptIndex + 1) % script.size();

        secondsUntilNextAttack = step.begin(this, world);
    }

    private boolean hasReachedNextPhase()
    {
        final List<BossPhase> phases;

        phases = definition.getPhases();

        return phaseIndex + 1 < phases.size() &&
               getHealth().getFraction() <= phases.get(phaseIndex + 1).getHealthThreshold();
    }

    /* starts one attack or a combo, then waits for the longest of them */
    private void startNextAttacks(final GameWorld world)
    {
        final BossPhase              phase;
        final Random                 random;
        final List<AttackDefinition> chosen;
        double                       longest;

        phase  = getCurrentPhase();
        random = world.getRandom();

        if(!phase.getCombos().isEmpty() && random.nextDouble() < phase.getComboChance())
        {
            chosen = phase.getCombos().get(random.nextInt(phase.getCombos().size()));
        }
        else
        {
            chosen = List.of(chooseSingleAttack(phase, random));
        }

        longest = 0.0;

        for(final AttackDefinition attack : chosen)
        {
            world.startAttack(attack);
            longest = Math.max(longest, attack.getWindupSeconds() + attack.getRecoverySeconds());
        }

        lastAttack             = chosen.get(0);
        secondsUntilNextAttack = longest;
    }

    /* a random attack, but never the same one twice in a row */
    private AttackDefinition chooseSingleAttack(final BossPhase phase,
                                                final Random    random)
    {
        final List<AttackDefinition> choices;

        choices = phase.getAttacks()
                       .stream()
                       .filter(attack -> attack != lastAttack)
                       .collect(Collectors.toList());

        if(choices.isEmpty())
        {
            /* the phase has only one attack, so it has to repeat */
            return phase.getAttacks().get(0);
        }

        return choices.get(random.nextInt(choices.size()));
    }
}
