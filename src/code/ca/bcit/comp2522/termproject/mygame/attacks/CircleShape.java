package ca.bcit.comp2522.termproject.mygame.attacks;

import ca.bcit.comp2522.termproject.mygame.engine.Vector2;

/**
 * A filled circle.
 *
 * @author Connor Whitesell
 * @version 1.0
 */
public class CircleShape extends AttackShape
{
    private final Vector2 center;
    private final double  radius;

    /**
     * Builds a circle.
     *
     * @param center the middle of the circle
     * @param radius the radius of the circle
     * @throws IllegalArgumentException if center is null or radius is not positive
     */
    public CircleShape(final Vector2 center,
                       final double  radius)
    {
        if(center == null)
        {
            throw new IllegalArgumentException("The centre must not be null");
        }

        if(radius <= 0.0)
        {
            throw new IllegalArgumentException("The radius must be positive");
        }

        this.center = center;
        this.radius = radius;
    }

    @Override
    public boolean hits(final Vector2 point,
                        final double  bodyRadius)
    {
        return center.distanceTo(point) < radius + bodyRadius;
    }

    @Override
    public void accept(final ShapeVisitor visitor)
    {
        visitor.visit(this);
    }

    /**
     * @return the middle of the circle
     */
    public Vector2 getCenter()
    {
        return center;
    }

    /**
     * @return the radius of the circle
     */
    public double getRadius()
    {
        return radius;
    }
}
