package ca.bcit.comp2522.termproject.mygame.attacks;

import ca.bcit.comp2522.termproject.mygame.combat.Boss;
import ca.bcit.comp2522.termproject.mygame.combat.GameWorld;
import ca.bcit.comp2522.termproject.mygame.engine.Vector2;

/**
 * A script step that walks the boss to a spot in the arena, given as an
 * offset from the arena's centre, and waits until it arrives.
 *
 * @author Connor Whitesell
 * @version 1.0
 */
public class MoveStep extends ScriptStep
{
    private final Vector2 offset;

    /**
     * Builds the step.
     *
     * @param offset where to go, relative to the arena centre (e.g. (0, -170)
     *               is above the centre)
     * @throws IllegalArgumentException if offset is null
     */
    public MoveStep(final Vector2 offset)
    {
        if(offset == null)
        {
            throw new IllegalArgumentException("The offset must not be null");
        }

        this.offset = offset;
    }

    @Override
    public double begin(final Boss      boss,
                        final GameWorld world)
    {
        return boss.moveTo(world.getArena().getCenter().add(offset));
    }

    /**
     * @return where the boss goes, relative to the arena centre
     */
    public Vector2 getOffset()
    {
        return offset;
    }
}
