package ca.bcit.comp2522.termproject.mygame.attacks;

/**
 * Something that does a different job for each kind of AttackShape (the
 * Visitor design pattern). A shape's accept() method calls the matching
 * visit() method, so the right code runs without any type checks.
 *
 * Adding a new kind of shape means adding one visit() method here, and the
 * compiler then points out every visitor that must handle it.
 *
 * @author Connor Whitesell
 * @version 1.0
 */
public interface ShapeVisitor
{
    /**
     * @param shape a circle
     */
    void visit(CircleShape shape);

    /**
     * @param shape a donut
     */
    void visit(DonutShape shape);

    /**
     * @param shape a cone
     */
    void visit(ConeShape shape);

    /**
     * @param shape a line
     */
    void visit(LineShape shape);
}
