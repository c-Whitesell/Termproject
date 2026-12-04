package ca.bcit.comp2522.termproject.mygame.attacks;

import java.util.ArrayList;
import java.util.List;

import ca.bcit.comp2522.termproject.mygame.combat.CircularArena;
import ca.bcit.comp2522.termproject.mygame.engine.Vector2;

/**
 * Ready-made ShapeFactory lambdas for the usual ways an attack is placed.
 * Shared by bosses (in code and from data files) and player abilities.
 *
 * @author Connor Whitesell
 * @version 1.0
 */
public final class ShapeFactories
{
    /* scattered circles land within this share of the arena radius */
    private static final double SCATTER_SPREAD = 0.85;

    private ShapeFactories()
    {
    }

    /**
     * @param radius the circle's radius
     * @return a circle centred on the target
     */
    public static ShapeFactory circleOnTarget(final double radius)
    {
        return (origin, target, random) -> List.of(new CircleShape(target, radius));
    }

    /**
     * @param radius the circle's radius
     * @return a circle centred on the origin (e.g. around the boss or the player)
     */
    public static ShapeFactory circleOnOrigin(final double radius)
    {
        return (origin, target, random) -> List.of(new CircleShape(origin, radius));
    }

    /**
     * Lines spreading out from the origin like the spokes of a wheel,
     * evenly spaced and turned to a random angle each time. The safe spots
     * are the gaps between them.
     *
     * @param count     how many lines
     * @param length    how far each line runs
     * @param halfWidth half of each line's width
     * @return the factory
     */
    public static ShapeFactory spokes(final int    count,
                                      final double length,
                                      final double halfWidth)
    {
        return (origin, target, random) ->
        {
            final List<AttackShape> lines;
            final double            start;

            lines = new ArrayList<>();
            start = random.nextDouble() * 2.0 * Math.PI;

            for(int i = 0; i < count; i++)
            {
                lines.add(new LineShape(origin, start + i * 2.0 * Math.PI / count, length, halfWidth));
            }

            return lines;
        };
    }

    /**
     * Like spokes(), but always at the same angle, for scripted fights
     * where a mechanic must look the same every time.
     *
     * @param count        how many lines
     * @param length       how far each line runs
     * @param halfWidth    half of each line's width
     * @param angleDegrees the direction of the first line, in degrees
     *                     (0 is right, 90 is down)
     * @return the factory
     */
    public static ShapeFactory spokesAt(final int    count,
                                        final double length,
                                        final double halfWidth,
                                        final double angleDegrees)
    {
        final double start;

        start = Math.toRadians(angleDegrees);

        return (origin, target, random) ->
        {
            final List<AttackShape> lines;

            lines = new ArrayList<>();

            for(int i = 0; i < count; i++)
            {
                lines.add(new LineShape(origin, start + i * 2.0 * Math.PI / count, length, halfWidth));
            }

            return lines;
        };
    }

    /**
     * Circles spaced evenly in a ring around the origin. The safe spots are
     * between the circles, or inside or outside the ring.
     *
     * @param count    how many circles
     * @param distance how far each circle's centre is from the origin
     * @param radius   the radius of each circle
     * @return the factory
     */
    public static ShapeFactory ringOfCircles(final int    count,
                                             final double distance,
                                             final double radius)
    {
        return (origin, target, random) ->
        {
            final List<AttackShape> circles;

            circles = new ArrayList<>();

            for(int i = 0; i < count; i++)
            {
                final Vector2 direction;

                direction = Vector2.fromAngle(i * 2.0 * Math.PI / count);
                circles.add(new CircleShape(origin.add(direction.multiply(distance)), radius));
            }

            return circles;
        };
    }

    /**
     * @param innerRadius the radius of the safe hole
     * @param outerRadius the radius of the outside edge
     * @return a donut centred on the origin
     */
    public static ShapeFactory donutOnOrigin(final double innerRadius,
                                             final double outerRadius)
    {
        return (origin, target, random) ->
            List.of(new DonutShape(origin, innerRadius, outerRadius));
    }

    /**
     * @param halfAngleDegrees half of the cone's width, in degrees
     * @param range            how far the cone reaches
     * @return a cone from the origin, pointing at the target
     */
    public static ShapeFactory coneTowardTarget(final double halfAngleDegrees,
                                                final double range)
    {
        return (origin, target, random) ->
            List.of(new ConeShape(origin,
                                  target.subtract(origin).angle(),
                                  Math.toRadians(halfAngleDegrees),
                                  range));
    }

    /**
     * @param length    how far the line runs
     * @param halfWidth half of the line's width
     * @return a line from the origin, running towards the target
     */
    public static ShapeFactory lineTowardTarget(final double length,
                                                final double halfWidth)
    {
        return (origin, target, random) ->
            List.of(new LineShape(origin, target.subtract(origin).angle(), length, halfWidth));
    }

    /**
     * Several circles at random spots in the arena. The square root of the
     * random distance spreads them evenly over the area, instead of bunching
     * them near the centre.
     *
     * @param arena  the arena to scatter them in
     * @param count  how many circles
     * @param radius the radius of each circle
     * @return the factory
     */
    public static ShapeFactory scatter(final CircularArena arena,
                                       final int           count,
                                       final double        radius)
    {
        return (origin, target, random) ->
        {
            final List<AttackShape> circles;

            circles = new ArrayList<>();

            for(int i = 0; i < count; i++)
            {
                final double angle;
                final double distance;

                angle    = random.nextDouble() * 2.0 * Math.PI;
                distance = Math.sqrt(random.nextDouble()) * arena.getRadius() * SCATTER_SPREAD;

                circles.add(new CircleShape(arena.getCenter()
                                                 .add(Vector2.fromAngle(angle).multiply(distance)),
                                            radius));
            }

            return circles;
        };
    }
}
