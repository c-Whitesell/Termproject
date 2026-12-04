package ca.bcit.comp2522.termproject.mygame.combat;

import org.junit.jupiter.api.Test;

import ca.bcit.comp2522.termproject.mygame.engine.Vector2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Checks the collision rules of the circular arena.
 *
 * @author Connor Whitesell
 * @version 1.0
 */
class CircularArenaTest
{
    private static final double  DELTA       = 1e-9;
    private static final double  RADIUS      = 100.0;
    private static final double  BODY_RADIUS = 10.0;
    private static final Vector2 CENTER      = new Vector2(200.0, 150.0);

    private final CircularArena arena = new CircularArena(CENTER, RADIUS);

    @Test
    void bodyAtTheCentreIsInside()
    {
        assertTrue(arena.contains(CENTER, BODY_RADIUS));
    }

    @Test
    void bodyTouchingTheEdgeFromInsideIsInside()
    {
        assertTrue(arena.contains(CENTER.add(RADIUS - BODY_RADIUS, 0.0), BODY_RADIUS));
    }

    @Test
    void bodyOverlappingTheEdgeIsOutside()
    {
        assertFalse(arena.contains(CENTER.add(RADIUS - BODY_RADIUS + 1.0, 0.0), BODY_RADIUS));
    }

    @Test
    void keepInsideLeavesAnInsideBodyAlone()
    {
        final Vector2 position;

        position = CENTER.add(20.0, -30.0);

        assertSame(position, arena.keepInside(position, BODY_RADIUS));
    }

    @Test
    void keepInsidePullsAnOutsideBodyBackToTheEdge()
    {
        final Vector2 result;

        result = arena.keepInside(CENTER.add(0.0, 500.0), BODY_RADIUS);

        assertEquals(CENTER.getX(), result.getX(), DELTA);
        assertEquals(CENTER.getY() + RADIUS - BODY_RADIUS, result.getY(), DELTA);
    }

    @Test
    void keepInsideWorksDiagonally()
    {
        final Vector2 result;

        result = arena.keepInside(CENTER.add(300.0, 300.0), BODY_RADIUS);

        assertEquals(RADIUS - BODY_RADIUS, result.distanceTo(CENTER), DELTA);
        assertTrue(arena.contains(result, BODY_RADIUS));
    }

    @Test
    void bodyTooBigToFitIsRejected()
    {
        assertThrows(IllegalArgumentException.class, () -> arena.keepInside(CENTER, RADIUS));
    }

    @Test
    void invalidArenasAreRejected()
    {
        assertThrows(IllegalArgumentException.class, () -> new CircularArena(CENTER, 0.0));
        assertThrows(IllegalArgumentException.class, () -> new CircularArena(null, RADIUS));
    }
}
