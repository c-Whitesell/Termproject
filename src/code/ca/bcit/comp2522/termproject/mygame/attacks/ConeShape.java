package ca.bcit.comp2522.termproject.mygame.attacks;

import ca.bcit.comp2522.termproject.mygame.engine.Vector2;

/**
 * A pie slice spreading out from an origin in one direction.
 *
 * @author Connor Whitesell
 * @version 1.0
 */
public class ConeShape extends AttackShape
{
    private static final double FULL_TURN = 2.0 * Math.PI;

    private final Vector2 origin;
    private final double  direction;
    private final double  halfAngle;
    private final double  range;

    /**
     * Builds a cone.
     *
     * @param origin    the point of the cone
     * @param direction the direction the middle of the cone points, in
     *                  radians (see Vector2.angle())
     * @param halfAngle half of the cone's width, in radians
     * @param range     how far the cone reaches
     * @throws IllegalArgumentException if origin is null, halfAngle is not between
     *                                  0 and PI, or range is not positive
     */
    public ConeShape(final Vector2 origin,
                     final double  direction,
                     final double  halfAngle,
                     final double  range)
    {
        if(origin == null)
        {
            throw new IllegalArgumentException("The origin must not be null");
        }

        if(halfAngle <= 0.0 || halfAngle > Math.PI)
        {
            throw new IllegalArgumentException("The half angle must be between 0 and PI");
        }

        if(range <= 0.0)
        {
            throw new IllegalArgumentException("The range must be positive");
        }

        this.origin    = origin;
        this.direction = direction;
        this.halfAngle = halfAngle;
        this.range     = range;
    }

    /**
     * {@inheritDoc}
     *
     * The body is hit if it is within range and its centre is inside the
     * cone's angle, widened slightly by the body's size.
     */
    @Override
    public boolean hits(final Vector2 point,
                        final double  bodyRadius)
    {
        final Vector2 offset;
        final double  distance;
        final double  angleOff;
        final double  sizeAllowance;

        offset   = point.subtract(origin);
        distance = offset.length();

        if(distance <= bodyRadius)
        {
            /* the body is on top of the cone's point */
            return true;
        }

        if(distance - bodyRadius >= range)
        {
            return false;
        }

        angleOff      = Math.abs(angleBetween(offset.angle(), direction));
        sizeAllowance = Math.asin(bodyRadius / distance);

        return angleOff <= halfAngle + sizeAllowance;
    }

    @Override
    public void accept(final ShapeVisitor visitor)
    {
        visitor.visit(this);
    }

    /**
     * @return the point of the cone
     */
    public Vector2 getOrigin()
    {
        return origin;
    }

    /**
     * @return the direction of the middle of the cone, in radians
     */
    public double getDirection()
    {
        return direction;
    }

    /**
     * @return half of the cone's width, in radians
     */
    public double getHalfAngle()
    {
        return halfAngle;
    }

    /**
     * @return how far the cone reaches
     */
    public double getRange()
    {
        return range;
    }

    /* the difference between two angles, from -PI to PI */
    private static double angleBetween(final double first,
                                       final double second)
    {
        double difference;

        difference = (first - second) % FULL_TURN;

        if(difference > Math.PI)
        {
            difference -= FULL_TURN;
        }
        else if(difference < -Math.PI)
        {
            difference += FULL_TURN;
        }

        return difference;
    }
}
