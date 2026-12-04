package ca.bcit.comp2522.termproject.mygame.attacks;

import java.util.List;
import java.util.Random;

import ca.bcit.comp2522.termproject.mygame.engine.Vector2;

/**
 * Builds the zones an attack covers, given where it comes from and what it is
 * aimed at. Usually written as a lambda, so each attack or ability can
 * describe its own shape in one line.
 *
 * @author Connor Whitesell
 * @version 1.0
 */
@FunctionalInterface
public interface ShapeFactory
{
    /**
     * Builds the zones.
     *
     * @param origin where the attack comes from (e.g. the boss or the player)
     * @param target the point the attack is aimed at
     * @param random randomness, for attacks with random placement
     * @return one or more zones
     */
    List<AttackShape> create(Vector2 origin,
                             Vector2 target,
                             Random  random);
}
