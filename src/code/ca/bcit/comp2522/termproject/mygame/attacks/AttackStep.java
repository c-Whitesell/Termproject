package ca.bcit.comp2522.termproject.mygame.attacks;

import java.util.ArrayList;
import java.util.List;

import ca.bcit.comp2522.termproject.mygame.combat.Boss;
import ca.bcit.comp2522.termproject.mygame.combat.GameWorld;

/**
 * A script step that starts one or more attacks at the same time, then waits
 * until the longest of them has landed and been recovered from.
 *
 * @author Connor Whitesell
 * @version 1.0
 */
public class AttackStep extends ScriptStep
{
    private final List<AttackDefinition> attacks;

    /**
     * Builds the step.
     *
     * @param attacks the attacks to start together
     * @throws IllegalArgumentException if attacks is null or empty
     */
    public AttackStep(final List<AttackDefinition> attacks)
    {
        if(attacks == null || attacks.isEmpty())
        {
            throw new IllegalArgumentException("An attack step needs at least one attack");
        }

        this.attacks = new ArrayList<>(attacks);
    }

    @Override
    public double begin(final Boss      boss,
                        final GameWorld world)
    {
        double longest;

        longest = 0.0;

        for(final AttackDefinition attack : attacks)
        {
            world.startAttack(attack);
            longest = Math.max(longest, attack.getWindupSeconds() + attack.getRecoverySeconds());
        }

        return longest;
    }
}
