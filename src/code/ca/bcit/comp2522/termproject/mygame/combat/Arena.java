package ca.bcit.comp2522.termproject.mygame.combat;

import ca.bcit.comp2522.termproject.mygame.engine.Vector2;

/**
 * The playable floor of an encounter: its shape and its collision rules.
 *
 * Arena only answers geometry questions ("is this body inside?", "where is
 * the nearest legal spot?"). It knows nothing about bosses, attacks or
 * drawing, so new shapes can be added later without touching those systems.
 *
 * @author Connor Whitesell
 * @version 1.0
 */
public abstract class Arena
{
    private final Vector2 center;

    /**
     * Builds an arena around a centre point.
     *
     * @param center the middle of the arena, in virtual pixels
     * @throws IllegalArgumentException if center is null
     */
    protected Arena(final Vector2 center)
    {
        if(center == null)
        {
            throw new IllegalArgumentException("The arena centre must not be null");
        }

        this.center = center;
    }

    /**
     * @return the middle of the arena
     */
    public Vector2 getCenter()
    {
        return center;
    }

    /**
     * Checks whether a round body is completely inside the arena.
     *
     * @param position   the centre of the body
     * @param bodyRadius the radius of the body
     * @return true if no part of the body is outside the arena
     */
    public abstract boolean contains(final Vector2 position,
                                     final double  bodyRadius);

    /**
     * Moves a round body back inside the arena if any part of it is outside.
     *
     * @param position   the centre of the body
     * @param bodyRadius the radius of the body
     * @return the position unchanged if the body is inside, otherwise the
     *         nearest position where it fits
     */
    public abstract Vector2 keepInside(final Vector2 position,
                                       final double  bodyRadius);
}
