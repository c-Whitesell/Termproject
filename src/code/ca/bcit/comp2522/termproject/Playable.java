package ca.bcit.comp2522.termproject;

/**
 * Something that can be played from the main menu.
 *
 * Main only knows about this interface, so adding another game
 * (such as MyGame) only requires implementing play() and adding
 * one menu choice.
 *
 * It has a single abstract method, so it is a functional interface.
 *
 * @author Connor Whitesell
 * @version 1.0
 */
@FunctionalInterface
public interface Playable
{
    /**
     * Plays the game. Returns only when the user has finished playing,
     * so that control goes back to the main menu.
     */
    void play();
}
