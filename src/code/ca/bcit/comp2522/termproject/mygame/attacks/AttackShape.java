package ca.bcit.comp2522.termproject.mygame.attacks;

import ca.bcit.comp2522.termproject.mygame.engine.Vector2;

/**
 * An area of the arena that an attack covers: the exact zone shown by a
 * telegraph and checked when the attack lands. The same shapes are used for
 * boss attacks and for the player's area abilities.
 *
 * Shapes only do geometry. They are drawn by visiting them with a
 * ShapeVisitor (the Visitor design pattern), so drawing code never has to
 * ask "which kind of shape is this?", and the shapes never need to know
 * anything about JavaFX.
 *
 * @author Connor Whitesell
 * @version 1.0
 */
public abstract class AttackShape
{
    /**
     * Builds a shape. Only subclasses (the kinds of shape) can be built.
     */
    protected AttackShape()
    {
    }

    /**
     * Checks whether a round body is touched by this shape.
     *
     * @param point      the centre of the body
     * @param bodyRadius the radius of the body
     * @return true if any part of the body is inside the shape
     */
    public abstract boolean hits(final Vector2 point,
                                 final double  bodyRadius);

    /**
     * Calls the visitor method that matches this kind of shape.
     *
     * @param visitor the visitor, e.g. a painter that draws telegraphs
     */
    public abstract void accept(final ShapeVisitor visitor);
}
