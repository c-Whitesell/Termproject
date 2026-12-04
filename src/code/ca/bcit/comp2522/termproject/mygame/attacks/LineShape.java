package ca.bcit.comp2522.termproject.mygame.attacks;

import ca.bcit.comp2522.termproject.mygame.engine.Vector2;

/**
 * A straight band (a long rectangle) starting at one end and running in one
 * direction.
 *
 * @author Connor Whitesell
 * @version 1.0
 */
public class LineShape extends AttackShape
{
    private final Vector2 start;
    private final Vector2 direction;
    private final double  length;
    private final double  halfWidth;

    /**
     * Builds a line.
     *
     * @param start     the middle of the starting end
     * @param angle     the direction the line runs, in radians (see Vector2.angle())
     * @param length    how far the line runs
     * @param halfWidth half of the line's width
     * @throws IllegalArgumentException if start is null or length or halfWidth is not positive
     */
    public LineShape(final Vector2 start,
                     final double  angle,
                     final double  length,
                     final double  halfWidth)
    {
        if(start == null)
        {
            throw new IllegalArgumentException("The start must not be null");
        }

        if(length <= 0.0 || halfWidth <= 0.0)
        {
            throw new IllegalArgumentException("The length and width must be positive");
        }

        this.start     = start;
        this.direction = Vector2.fromAngle(angle);
        this.length    = length;
        this.halfWidth = halfWidth;
    }

    /**
     * {@inheritDoc}
     *
     * The body's centre is measured along the line (dot product) and across
     * it (cross product), then compared with the line's size grown by the
     * body's radius.
     */
    @Override
    public boolean hits(final Vector2 point,
                        final double  bodyRadius)
    {
        final Vector2 offset;
        final double  along;
        final double  across;

        offset = point.subtract(start);
        along  = offset.dot(direction);
        across = Math.abs(offset.cross(direction));

        return along > -bodyRadius &&
               along < length + bodyRadius &&
               across < halfWidth + bodyRadius;
    }

    @Override
    public void accept(final ShapeVisitor visitor)
    {
        visitor.visit(this);
    }

    /**
     * @return the middle of the starting end
     */
    public Vector2 getStart()
    {
        return start;
    }

    /**
     * @return the direction the line runs, in radians
     */
    public double getAngle()
    {
        return direction.angle();
    }

    /**
     * @return how far the line runs
     */
    public double getLength()
    {
        return length;
    }

    /**
     * @return half of the line's width
     */
    public double getHalfWidth()
    {
        return halfWidth;
    }
}
