package ca.bcit.comp2522.termproject.mygame.attacks;

import java.util.Collections;
import java.util.List;
import java.util.Random;

import ca.bcit.comp2522.termproject.mygame.engine.Vector2;

/**
 * One boss attack in progress: its telegraph is on the floor and it will
 * land when its wind-up is over. Several can be active at once, so the
 * player may have to find a spot that is safe from all of them.
 *
 * @author Connor Whitesell
 * @version 1.0
 */
public class ActiveAttack
{
    private final AttackDefinition definition;
    private final Vector2          origin;
    private List<AttackShape>      shapes;
    private double                 elapsedSeconds;

    /**
     * Starts an attack and places its telegraph.
     *
     * @param definition     the attack
     * @param origin         where it comes from (the boss's attack origin)
     * @param playerPosition where the player is now
     * @param random         randomness, for attacks with random placement
     * @throws IllegalArgumentException if a value is null
     */
    public ActiveAttack(final AttackDefinition definition,
                        final Vector2          origin,
                        final Vector2          playerPosition,
                        final Random           random)
    {
        if(definition == null || origin == null || playerPosition == null || random == null)
        {
            throw new IllegalArgumentException("The definition, origin, player position and random must not be null");
        }

        this.definition     = definition;
        this.origin         = origin;
        this.elapsedSeconds = 0.0;
        this.shapes         = buildShapes(playerPosition, random);
    }

    /**
     * Moves the attack forward in time. A tracking attack follows the player
     * until it locks.
     *
     * @param seconds        the time that has passed
     * @param playerPosition where the player is now
     * @param random         randomness, for attacks with random placement
     */
    public void update(final double  seconds,
                       final Vector2 playerPosition,
                       final Random  random)
    {
        elapsedSeconds += seconds;

        if(definition.getTargeting() == Targeting.TRACK_PLAYER && !isLocked())
        {
            shapes = buildShapes(playerPosition, random);
        }
    }

    /**
     * @return true once the wind-up is over and the attack should land
     */
    public boolean isReadyToResolve()
    {
        return elapsedSeconds >= definition.getWindupSeconds();
    }

    /**
     * @return true if the attack no longer follows the player
     */
    public boolean isLocked()
    {
        return elapsedSeconds >= definition.getWindupSeconds() - definition.getLockSeconds();
    }

    /**
     * Checks whether a round body is standing in any of the attack's zones.
     *
     * @param point      the centre of the body
     * @param bodyRadius the radius of the body
     * @return true if the body would be hit
     */
    public boolean hits(final Vector2 point,
                        final double  bodyRadius)
    {
        return shapes.stream().anyMatch(shape -> shape.hits(point, bodyRadius));
    }

    /**
     * @return the attack's description
     */
    public AttackDefinition getDefinition()
    {
        return definition;
    }

    /**
     * @return the zones, which cannot be changed through this list
     */
    public List<AttackShape> getShapes()
    {
        return Collections.unmodifiableList(shapes);
    }

    /**
     * @return how far through the wind-up the attack is, from 0.0 to 1.0
     */
    public double getProgress()
    {
        return Math.min(1.0, elapsedSeconds / definition.getWindupSeconds());
    }

    private List<AttackShape> buildShapes(final Vector2 playerPosition,
                                          final Random  random)
    {
        final Vector2 target;

        if(definition.getTargeting() == Targeting.FIXED)
        {
            target = origin;
        }
        else
        {
            target = playerPosition;
        }

        return definition.getShapes().create(origin, target, random);
    }
}
