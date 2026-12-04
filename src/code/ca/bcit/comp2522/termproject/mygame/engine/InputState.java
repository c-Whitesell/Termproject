package ca.bcit.comp2522.termproject.mygame.engine;

import java.util.HashSet;
import java.util.Set;
import javafx.scene.input.KeyCode;

/**
 * What the player is pressing right now, collected from JavaFX events and
 * read by the game on each update.
 *
 * JavaFX reports input as events ("W went down", "W came up"), but the game
 * wants to ask questions during an update ("is W held?"). This class records
 * the events so the game can ask. It separates two kinds of question:
 * - held:    true for as long as the key is down (used for movement)
 * - pressed: true only on the first update after the key went down (used for
 *            one-off actions, so holding a key does not repeat the action)
 *
 * JavaFX delivers events and runs the game loop on the same thread, so no
 * locking is needed.
 *
 * @author Connor Whitesell
 * @version 1.0
 */
public class InputState
{
    private final Set<KeyCode> heldKeys;
    private final Set<KeyCode> pressedKeys;
    private Vector2            mousePosition;

    /**
     * Starts with nothing pressed and the mouse in the middle of the screen.
     */
    public InputState()
    {
        heldKeys      = new HashSet<>();
        pressedKeys   = new HashSet<>();
        mousePosition = new Vector2(GameConfig.VIRTUAL_WIDTH / 2.0,
                                    GameConfig.VIRTUAL_HEIGHT / 2.0);
    }

    /**
     * Records that a key went down. The operating system repeats this event
     * while a key is held, so a key only counts as newly pressed if it was
     * not already held.
     *
     * @param key the key
     */
    public void keyPressed(final KeyCode key)
    {
        if(heldKeys.add(key))
        {
            pressedKeys.add(key);
        }
    }

    /**
     * Records that a key came up.
     *
     * @param key the key
     */
    public void keyReleased(final KeyCode key)
    {
        heldKeys.remove(key);
    }

    /**
     * Records where the mouse is.
     *
     * @param position the mouse position in virtual pixels
     */
    public void mouseMoved(final Vector2 position)
    {
        mousePosition = position;
    }

    /**
     * Forgets every key. Used when the window loses focus, because the
     * key-released events would then go to another program and the keys
     * would look stuck.
     */
    public void releaseAll()
    {
        heldKeys.clear();
        pressedKeys.clear();
    }

    /**
     * @param key the key
     * @return true while the key is held down
     */
    public boolean isHeld(final KeyCode key)
    {
        return heldKeys.contains(key);
    }

    /**
     * @param key the key
     * @return true only on the first update after the key went down
     */
    public boolean wasPressed(final KeyCode key)
    {
        return pressedKeys.contains(key);
    }

    /**
     * @return the mouse position in virtual pixels
     */
    public Vector2 getMousePosition()
    {
        return mousePosition;
    }

    /**
     * Called after every update, so that "pressed" lasts for one update only.
     */
    public void endTick()
    {
        pressedKeys.clear();
    }
}
