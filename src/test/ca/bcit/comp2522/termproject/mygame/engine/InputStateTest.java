package ca.bcit.comp2522.termproject.mygame.engine;

import javafx.scene.input.KeyCode;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Checks the difference between "held" and "pressed" in InputState.
 *
 * @author Connor Whitesell
 * @version 1.0
 */
class InputStateTest
{
    private final InputState input = new InputState();

    @Test
    void pressedLastsOneUpdateButHeldContinues()
    {
        input.keyPressed(KeyCode.W);

        assertTrue(input.wasPressed(KeyCode.W));
        assertTrue(input.isHeld(KeyCode.W));

        input.endTick();

        assertFalse(input.wasPressed(KeyCode.W));
        assertTrue(input.isHeld(KeyCode.W));
    }

    @Test
    void keyRepeatDoesNotCountAsANewPress()
    {
        input.keyPressed(KeyCode.SPACE);
        input.endTick();
        /* the operating system repeats key-down events while a key is held */
        input.keyPressed(KeyCode.SPACE);

        assertFalse(input.wasPressed(KeyCode.SPACE));
    }

    @Test
    void releaseEndsHeld()
    {
        input.keyPressed(KeyCode.A);
        input.keyReleased(KeyCode.A);

        assertFalse(input.isHeld(KeyCode.A));
    }

    @Test
    void releaseAllForgetsEverything()
    {
        input.keyPressed(KeyCode.W);
        input.keyPressed(KeyCode.D);
        input.releaseAll();

        assertFalse(input.isHeld(KeyCode.W));
        assertFalse(input.isHeld(KeyCode.D));
        assertFalse(input.wasPressed(KeyCode.W));
    }
}
