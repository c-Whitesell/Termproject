package ca.bcit.comp2522.termproject.mygame.attacks;

import ca.bcit.comp2522.termproject.mygame.engine.Vector2;

/**
 * A ring: everything between an inner and an outer circle. The hole in the
 * middle is the safe spot.
 *
 * @author Connor Whitesell
 * @version 1.0
 */
public class DonutShape extends AttackShape
{
    private final Vector2 center;
    private final double  innerRadius;
    private final double  outerRadius;

    /**
     * Builds a donut.
     *
     * @param center      the middle of the donut
     * @param innerRadius the radius of the safe hole
     * @param outerRadius the radius of the outside edge
     * @throws IllegalArgumentException if center is null or the radii are not
     *                                  0 &lt;= inner &lt; outer
     */
    public DonutShape(final Vector2 center,
                      final double  innerRadius,
                      final double  outerRadius)
    {
        if(center == null)
        {
            throw new IllegalArgumentException("The centre must not be null");
        }

        if(innerRadius < 0.0 || outerRadius <= innerRadius)
        {
            throw new IllegalArgumentException("The inner radius must be smaller " +
                                               "than the outer radius");
        }

        this.center      = center;
        this.innerRadius = innerRadius;
        this.outerRadius = outerRadius;
    }

    /**
     * {@inheritDoc}
     *
     * The body is hit if it reaches past the inner edge and is not
     * completely beyond the outer edge.
     */
    @Override
    public boolean hits(final Vector2 point,
                        final double  bodyRadius)
    {
        final double distance;

        distance = center.distanceTo(point);

        return distance + bodyRadius > innerRadius &&
               distance - bodyRadius < outerRadius;
    }

    @Override
    public void accept(final ShapeVisitor visitor)
    {
        visitor.visit(this);
    }

    /**
     * @return the middle of the donut
     */
    public Vector2 getCenter()
    {
        return center;
    }

    /**
     * @return the radius of the safe hole
     */
    public double getInnerRadius()
    {
        return innerRadius;
    }

    /**
     * @return the radius of the outside edge
     */
    public double getOuterRadius()
    {
        return outerRadius;
    }
}
