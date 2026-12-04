package ca.bcit.comp2522.termproject.mygame.engine;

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

    /**
     * @param other another vector
     * @return the dot product; tells how far this vector reaches along the
     *         other one when the other one has length 1
     */
    public double dot(final Vector2 other)
    {
        return x * other.x + y * other.y;
    }

    /**
     * @param other another vector
     * @return the 2D cross product; when the other vector has length 1, its
     *         size is how far this vector is to the side of the other one
     */
    public double cross(final Vector2 other)
    {
        return x * other.y - y * other.x;
    }

    /**
     * @return the direction of this vector in radians, measured from the
     *         right; positive angles turn clockwise on screen (y points down)
     */
    public double angle()
    {
        return Math.atan2(y, x);
    }

    /**
     * @param radians the angle to turn by; positive turns clockwise on screen
     * @return this vector turned by the angle
     */
    public Vector2 rotate(final double radians)
    {
        final double cos;
        final double sin;

        cos = Math.cos(radians);
        sin = Math.sin(radians);

        return new Vector2(x * cos - y * sin, x * sin + y * cos);
    }

    /**
     * @param radians a direction, measured as in angle()
     * @return a vector of length 1 pointing that way
     */
    public static Vector2 fromAngle(final double radians)
    {
        return new Vector2(Math.cos(radians), Math.sin(radians));
    }

    @Override
    public String toString()
    {
        return String.format("(%.1f, %.1f)", x, y);
    }
}
