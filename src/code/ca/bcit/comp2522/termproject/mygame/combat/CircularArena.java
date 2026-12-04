package ca.bcit.comp2522.termproject.mygame.combat;

import ca.bcit.comp2522.termproject.mygame.engine.Vector2;

/**
 * A round arena with a solid edge.
 *
 * @author Connor Whitesell
 * @version 1.0
 */
public class CircularArena extends Arena
{
    private final double radius;

    /**
     * Builds a circular arena.
     *
     * @param center the middle of the arena
     * @param radius the radius of the arena
     * @throws IllegalArgumentException if center is null or radius is not positive
     */
    public CircularArena(final Vector2 center,
                         final double  radius)
    {
        super(center);

        if(radius <= 0.0)
        {
            throw new IllegalArgumentException("The arena radius must be positive");
        }

        this.radius = radius;
    }

    /**
     * @return the radius of the arena
     */
    public double getRadius()
    {
        return radius;
    }

    @Override
    public boolean contains(final Vector2 position,
                            final double  bodyRadius)
    {
        return getCenter().distanceTo(position) + bodyRadius <= radius;
    }

    /**
     * {@inheritDoc}
     *
     * A body outside the edge is pulled straight back towards the centre
     * until it touches the edge from the inside, so sliding along the wall
     * feels smooth.
     *
     * @throws IllegalArgumentException if the body is too big to fit at all
     */
    @Override
    public Vector2 keepInside(final Vector2 position,
                              final double  bodyRadius)
    {
        final Vector2 outward;

        if(bodyRadius >= radius)
        {
            throw new IllegalArgumentException("A body of radius " + bodyRadius +
                                               " cannot fit in the arena");
        }

        if(contains(position, bodyRadius))
        {
            return position;
        }

        outward = position.subtract(getCenter()).normalize();

        return getCenter().add(outward.multiply(radius - bodyRadius));
    }
}
