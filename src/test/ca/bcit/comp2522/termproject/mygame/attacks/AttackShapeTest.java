package ca.bcit.comp2522.termproject.mygame.attacks;

import org.junit.jupiter.api.Test;

import ca.bcit.comp2522.termproject.mygame.engine.Vector2;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Checks the hit rules of every attack shape, including bodies that only
 * just touch a shape's edge.
 *
 * @author Connor Whitesell
 * @version 1.0
 */
class AttackShapeTest
{
    private static final Vector2 ORIGIN = new Vector2(100.0, 100.0);
    private static final double  BODY   = 10.0;
    /* pointing right; Vector2.angle() of (1, 0) */
    private static final double  RIGHT  = 0.0;

    @Test
    void circleHitsInsideAndTouchingButNotOutside()
    {
        final CircleShape circle;

        circle = new CircleShape(ORIGIN, 50.0);

        assertTrue(circle.hits(ORIGIN, BODY));
        assertTrue(circle.hits(ORIGIN.add(55.0, 0.0), BODY));
        assertFalse(circle.hits(ORIGIN.add(61.0, 0.0), BODY));
    }

    @Test
    void donutMissesTheSafeHoleAndBeyondTheEdge()
    {
        final DonutShape donut;

        donut = new DonutShape(ORIGIN, 50.0, 150.0);

        assertFalse(donut.hits(ORIGIN, BODY));
        assertFalse(donut.hits(ORIGIN.add(39.0, 0.0), BODY));
        assertTrue(donut.hits(ORIGIN.add(45.0, 0.0), BODY));
        assertTrue(donut.hits(ORIGIN.add(100.0, 0.0), BODY));
        assertFalse(donut.hits(ORIGIN.add(161.0, 0.0), BODY));
    }

    @Test
    void coneHitsInFrontButNotBehindOrToTheSide()
    {
        final ConeShape cone;

        cone = new ConeShape(ORIGIN, RIGHT, Math.toRadians(30.0), 200.0);

        assertTrue(cone.hits(ORIGIN.add(100.0, 0.0), BODY));
        assertTrue(cone.hits(ORIGIN.add(100.0, 50.0), BODY));
        assertFalse(cone.hits(ORIGIN.add(-100.0, 0.0), BODY));
        assertFalse(cone.hits(ORIGIN.add(0.0, 100.0), BODY));
        assertFalse(cone.hits(ORIGIN.add(215.0, 0.0), BODY));
    }

    @Test
    void coneWorksAcrossTheLeftDirection()
    {
        final ConeShape cone;

        /* pointing left (angle PI): checks the angle wrap-around at +PI/-PI */
        cone = new ConeShape(ORIGIN, Math.PI, Math.toRadians(30.0), 200.0);

        assertTrue(cone.hits(ORIGIN.add(-100.0, 10.0), BODY));
        assertTrue(cone.hits(ORIGIN.add(-100.0, -10.0), BODY));
        assertFalse(cone.hits(ORIGIN.add(100.0, 0.0), BODY));
    }

    @Test
    void bodyOnTheConePointIsHit()
    {
        assertTrue(new ConeShape(ORIGIN, RIGHT, Math.toRadians(10.0), 100.0).hits(ORIGIN, BODY));
    }

    @Test
    void lineHitsAlongItsLengthButNotBesideBehindOrPastTheEnd()
    {
        final LineShape line;

        line = new LineShape(ORIGIN, RIGHT, 300.0, 20.0);

        assertTrue(line.hits(ORIGIN.add(150.0, 0.0), BODY));
        assertTrue(line.hits(ORIGIN.add(150.0, 25.0), BODY));
        assertFalse(line.hits(ORIGIN.add(150.0, 35.0), BODY));
        assertFalse(line.hits(ORIGIN.add(-15.0, 0.0), BODY));
        assertFalse(line.hits(ORIGIN.add(315.0, 0.0), BODY));
    }

    @Test
    void diagonalLineFollowsItsAngle()
    {
        final LineShape line;

        line = new LineShape(ORIGIN, Math.toRadians(45.0), 300.0, 20.0);

        assertTrue(line.hits(ORIGIN.add(100.0, 100.0), BODY));
        assertFalse(line.hits(ORIGIN.add(100.0, -100.0), BODY));
    }
}
