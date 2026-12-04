package ca.bcit.comp2522.termproject.mygame.combat;

import ca.bcit.comp2522.termproject.mygame.engine.Vector2;

/**
 * A short message that rises and fades over the arena, such as a damage
 * number or "Dodged!".
 *
 * @author Connor Whitesell
 * @version 1.0
 */
public class FloatingText
{
    /**
     * What the text is about, which decides its colour.
     */
    public enum Kind
    {
        /**
         * Damage dealt to a boss.
         */
        BOSS_DAMAGE,

        /**
         * A critical hit on a boss.
         */
        BOSS_CRIT,

        /**
         * Damage taken by the player.
         */
        PLAYER_DAMAGE,

        /**
         * Health restored to the player.
         */
        HEAL,

        /**
         * Any other message, e.g. "Dodged!".
         */
        INFO
    }

    private static final double DURATION_SECONDS = 0.9;
    private static final double RISE_SPEED       = 40.0;

    private final String text;
    private final Kind   kind;
    private Vector2      position;
    private double       secondsLeft;

    /**
     * Builds a floating text.
     *
     * @param position where the text appears
     * @param text     the message
     * @param kind     what the text is about
     * @throws IllegalArgumentException if a value is null
     */
    public FloatingText(final Vector2 position,
                        final String  text,
                        final Kind    kind)
    {
        if(position == null || text == null || kind == null)
        {
            throw new IllegalArgumentException("The position, text and kind must not be null");
        }

        this.position    = position;
        this.text        = text;
        this.kind        = kind;
        this.secondsLeft = DURATION_SECONDS;
    }

    /**
     * Moves the text up and ages it.
     *
     * @param seconds the time that has passed
     */
    public void update(final double seconds)
    {
        position     = position.add(0.0, -RISE_SPEED * seconds);
        secondsLeft -= seconds;
    }

    /**
     * @return true once the text has faded out
     */
    public boolean isExpired()
    {
        return secondsLeft <= 0.0;
    }

    /**
     * @return how visible the text is, from 1.0 (new) to 0.0 (gone)
     */
    public double getStrength()
    {
        return Math.max(0.0, secondsLeft / DURATION_SECONDS);
    }

    /**
     * @return where the text is
     */
    public Vector2 getPosition()
    {
        return position;
    }

    /**
     * @return the message
     */
    public String getText()
    {
        return text;
    }

    /**
     * @return what the text is about
     */
    public Kind getKind()
    {
        return kind;
    }
}
