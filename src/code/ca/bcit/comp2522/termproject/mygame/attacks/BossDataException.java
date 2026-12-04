package ca.bcit.comp2522.termproject.mygame.attacks;

/**
 * Thrown when a boss data file cannot be read or is not in the expected
 * format. It is a checked exception, so the code that loads a boss is made to
 * decide what happens if the file is broken.
 *
 * @author Connor Whitesell
 * @version 1.0
 */
public class BossDataException extends Exception
{
    /**
     * Builds the exception.
     *
     * @param message what is wrong, including the file and line where possible
     */
    public BossDataException(final String message)
    {
        super(message);
    }

    /**
     * Builds the exception for a problem that came from another exception.
     *
     * @param message what is wrong
     * @param cause   the original exception
     */
    public BossDataException(final String    message,
                             final Throwable cause)
    {
        super(message, cause);
    }
}
