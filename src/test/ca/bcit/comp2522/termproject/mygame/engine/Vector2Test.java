package ca.bcit.comp2522.termproject.mygame.engine;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

/**
 * Checks the Vector2 maths.
 *
 * @author Connor Whitesell
 * @version 1.0
 */
class Vector2Test
{
    private static final double DELTA = 1e-9;

    @Test
    void addBothForms()
    {
        final Vector2 start;

        start = new Vector2(1.0, 2.0);

        assertVector(4.0, 6.0, start.add(new Vector2(3.0, 4.0)));
        assertVector(4.0, 6.0, start.add(3.0, 4.0));
    }

    @Test
    void subtractAndMultiply()
    {
        assertVector(-2.0, 3.0, new Vector2(1.0, 5.0).subtract(new Vector2(3.0, 2.0)));
        assertVector(3.0, -6.0, new Vector2(1.0, -2.0).multiply(3.0));
    }

    @Test
    void lengthAndDistance()
    {
        assertEquals(5.0, new Vector2(3.0, 4.0).length(), DELTA);
        assertEquals(5.0, new Vector2(1.0, 1.0).distanceTo(new Vector2(4.0, 5.0)), DELTA);
    }

    @Test
    void normalizeGivesLengthOne()
    {
        final Vector2 diagonal;

        diagonal = new Vector2(1.0, 1.0).normalize();

        assertEquals(1.0, diagonal.length(), DELTA);
        assertEquals(diagonal.getX(), diagonal.getY(), DELTA);
    }

    @Test
    void normalizeOfZeroIsZero()
    {
        assertSame(Vector2.ZERO, new Vector2(0.0, 0.0).normalize());
    }

    private static void assertVector(final double  expectedX,
                                     final double  expectedY,
                                     final Vector2 actual)
    {
        assertEquals(expectedX, actual.getX(), DELTA);
        assertEquals(expectedY, actual.getY(), DELTA);
    }
}
