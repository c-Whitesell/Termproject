package ca.bcit.comp2522.termproject.numbergame;

/**
 * The board of the number game: 20 slots in a row, filled with numbers one at a
 * time. The numbers must always read from lowest to highest, so a number can
 * only go into an empty slot if the nearest filled slot on its left is not
 * higher and the nearest filled slot on its right is not lower. (Equal
 * numbers may sit next to each other.)
 *
 * This class holds only the game state and rules; it knows nothing about the GUI.
 *
 * @author Connor Whitesell
 * @version 1.0
 */
public class NumberBoard
{
    /**
     * The number of slots on the board.
     */
    public static final int NUM_SLOTS = 20;

    /* the numbers in the game are at least 1, so 0 can mark an empty slot */
    private static final int EMPTY = 0;

    private final int[] slots;
    private int         numPlaced;

    /**
     * Builds an empty board.
     */
    public NumberBoard()
    {
        slots     = new int[NUM_SLOTS];
        numPlaced = 0;
    }

    /**
     * Empties every slot.
     */
    public void reset()
    {
        for(int i = 0; i < NUM_SLOTS; i++)
        {
            slots[i] = EMPTY;
        }

        numPlaced = 0;
    }

    /**
     * @param index the slot, from 0 to 19
     * @return true if nothing has been placed in the slot
     */
    public boolean isEmpty(final int index)
    {
        return slots[index] == EMPTY;
    }

    /**
     * @param index the slot, from 0 to 19
     * @return the number in the slot (only meaningful if the slot is not empty)
     */
    public int getNumber(final int index)
    {
        return slots[index];
    }

    /**
     * @return how many numbers have been placed
     */
    public int getNumPlaced()
    {
        return numPlaced;
    }

    /**
     * @return true if every slot is filled
     */
    public boolean isFull()
    {
        return numPlaced == NUM_SLOTS;
    }

    /**
     * Checks whether a number could go into a slot, without placing it.
     *
     * @param index  the slot, from 0 to 19
     * @param number the number to place
     * @return true if the slot exists, is empty, and keeps the numbers in order
     */
    public boolean isValidPlacement(final int index,
                                    final int number)
    {
        if(index < 0 || index >= NUM_SLOTS || !isEmpty(index))
        {
            return false;
        }

        return fitsLeft(index, number) && fitsRight(index, number);
    }

    /**
     * Checks whether a number could go into any slot.
     *
     * @param number the number to place
     * @return true if at least one slot is valid
     */
    public boolean hasValidPlacement(final int number)
    {
        for(int i = 0; i < NUM_SLOTS; i++)
        {
            if(isValidPlacement(i, number))
            {
                return true;
            }
        }

        return false;
    }

    /**
     * Places a number if the slot is valid. Otherwise the board is unchanged.
     *
     * @param index  the slot, from 0 to 19
     * @param number the number to place
     * @return true if the number was placed
     */
    public boolean place(final int index,
                         final int number)
    {
        if(!isValidPlacement(index, number))
        {
            return false;
        }

        slots[index] = number;
        numPlaced++;

        return true;
    }

    /* the nearest filled slot to the left must not be higher than the number */
    private boolean fitsLeft(final int index,
                             final int number)
    {
        for(int i = index - 1; i >= 0; i--)
        {
            if(slots[i] != EMPTY)
            {
                return slots[i] <= number;
            }
        }

        return true;
    }

    /* the nearest filled slot to the right must not be lower than the number */
    private boolean fitsRight(final int index,
                              final int number)
    {
        for(int i = index + 1; i < NUM_SLOTS; i++)
        {
            if(slots[i] != EMPTY)
            {
                return slots[i] >= number;
            }
        }

        return true;
    }
}
