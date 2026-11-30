/**
 * An immutable 2D vector, used for positions, directions and velocities in
 * virtual-screen pixels. Every operation returns a new vector, so a Vector2
 * can be shared safely.
 *
 * @author Connor Whitesell
 * @version 1.0
 */
public final class Vector2
{
    /**
     * The vector (0, 0).
     */
    public static final Vector2 ZERO = new Vector2(0.0, 0.0);

    private final double x;
    private final double y;

    /**
     * Builds a vector.
     *
     * @param x the horizontal part; positive is to the right
     * @param y the vertical part; positive is down, as on the screen
     */
    public Vector2(final double x,
                   final double y)
    {
        this.x = x;
        this.y = y;
    }

    /**
     * @return the horizontal part
     */
    public double getX()
    {
        return x;
    }

    /**
     * @return the vertical part
     */
    public double getY()
    {
        return y;
    }

    /**
     * @param other the vector to add
     * @return this vector plus the other one
     */
    public Vector2 add(final Vector2 other)
    {
        return add(other.x, other.y);
    }

    /**
     * @param dx the amount to add horizontally
     * @param dy the amount to add vertically
     * @return this vector moved by (dx, dy)
     */
    public Vector2 add(final double dx,
                       final double dy)
    {
        return new Vector2(x + dx, y + dy);
    }

    /**
     * @param other the vector to subtract
     * @return this vector minus the other one
     */
    public Vector2 subtract(final Vector2 other)
    {
        return new Vector2(x - other.x, y - other.y);
    }

    /**
     * @param factor the amount to multiply by
     * @return this vector scaled by the factor
     */
    public Vector2 multiply(final double factor)
    {
        return new Vector2(x * factor, y * factor);
    }

    /**
     * @return the length of this vector
     */
    public double length()
    {
        return Math.sqrt(x * x + y * y);
    }

    /**
     * @param other another point
     * @return the distance between this point and the other one
     */
    public double distanceTo(final Vector2 other)
    {
        return subtract(other).length();
    }

    /**
     * @return a vector of length 1 pointing the same way, or ZERO if this
     *         vector has no length (and so no direction)
     */
    public Vector2 normalize()
    {
        final double length;

        length = length();

        if(length == 0.0)
        {
            return ZERO;
        }

        return new Vector2(x / length, y / length);
    }

    @Override
    public String toString()
    {
        return String.format("(%.1f, %.1f)", x, y);
    }
}
