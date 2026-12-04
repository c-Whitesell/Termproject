package ca.bcit.comp2522.termproject.wordgame;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/**
 * The results of one WordGame session (one or more ten-question games),
 * with the ability to be written to and read from a score file.
 *
 * First-attempt answers are worth 2 points, second-attempt answers 1 point
 * and incorrect answers 0 points.
 *
 * @author Connor Whitesell
 * @version 1.0
 */
public class Score
{
    private static final DateTimeFormatter FORMATTER;
    private static final String            MESSAGE_DATE_FORMAT;
    private static final String            DATE_LABEL;
    private static final String            GAMES_LABEL;
    private static final String            FIRST_LABEL;
    private static final String            SECOND_LABEL;
    private static final String            INCORRECT_LABEL;
    private static final int               FIRST_ATTEMPT_POINTS  = 2;
    private static final int               SECOND_ATTEMPT_POINTS = 1;

    static
    {
        FORMATTER           = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        MESSAGE_DATE_FORMAT = "yyyy-MM-dd 'at' HH:mm:ss";
        DATE_LABEL          = "Date and Time: ";
        GAMES_LABEL         = "Games Played: ";
        FIRST_LABEL         = "Correct First Attempts: ";
        SECOND_LABEL        = "Correct Second Attempts: ";
        INCORRECT_LABEL     = "Incorrect Attempts: ";
    }

    private final LocalDateTime dateTimePlayed;
    private final int           numGamesPlayed;
    private final int           numCorrectFirstAttempt;
    private final int           numCorrectSecondAttempt;
    private final int           numIncorrectTwoAttempts;

    /**
     * Builds a Score.
     *
     * @param dateTimePlayed          when the session was saved
     * @param numGamesPlayed          number of ten-question games played
     * @param numCorrectFirstAttempt  answers correct on the first attempt
     * @param numCorrectSecondAttempt answers correct on the second attempt
     * @param numIncorrectTwoAttempts answers incorrect on both attempts
     * @throws IllegalArgumentException if dateTimePlayed is null or a count is negative
     */
    public Score(final LocalDateTime dateTimePlayed,
                 final int           numGamesPlayed,
                 final int           numCorrectFirstAttempt,
                 final int           numCorrectSecondAttempt,
                 final int           numIncorrectTwoAttempts)
    {
        if(dateTimePlayed == null)
        {
            throw new IllegalArgumentException("The date and time must not be null");
        }

        if(numGamesPlayed < 0 || numCorrectFirstAttempt < 0 ||
           numCorrectSecondAttempt < 0 || numIncorrectTwoAttempts < 0)
        {
            throw new IllegalArgumentException("Game and answer counts must not be negative");
        }

        this.dateTimePlayed          = dateTimePlayed;
        this.numGamesPlayed          = numGamesPlayed;
        this.numCorrectFirstAttempt  = numCorrectFirstAttempt;
        this.numCorrectSecondAttempt = numCorrectSecondAttempt;
        this.numIncorrectTwoAttempts = numIncorrectTwoAttempts;
    }

    /**
     * @return the date and time this session was played
     */
    public LocalDateTime getDateTimePlayed()
    {
        return dateTimePlayed;
    }

    /**
     * @return the number of games played in this session
     */
    public int getNumGamesPlayed()
    {
        return numGamesPlayed;
    }

    /**
     * @return the number of answers correct on the first attempt
     */
    public int getNumCorrectFirstAttempt()
    {
        return numCorrectFirstAttempt;
    }

    /**
     * @return the number of answers correct on the second attempt
     */
    public int getNumCorrectSecondAttempt()
    {
        return numCorrectSecondAttempt;
    }

    /**
     * @return the number of answers incorrect on both attempts
     */
    public int getNumIncorrectTwoAttempts()
    {
        return numIncorrectTwoAttempts;
    }

    /**
     * @return the total points of this session
     */
    public int getScore()
    {
        return numCorrectFirstAttempt * FIRST_ATTEMPT_POINTS +
               numCorrectSecondAttempt * SECOND_ATTEMPT_POINTS;
    }

    /**
     * @return the total points divided by the games played,
     *         or 0 if no games were played
     */
    public double getAveragePointsPerGame()
    {
        if(numGamesPlayed <= 0)
        {
            return 0.0;
        }

        return (double) getScore() / numGamesPlayed;
    }

    /**
     * @return the date and time in the form used in the high score
     *         messages, e.g. 2023-10-31 at 14:30:01
     */
    public String getDateAndTimeText()
    {
        return dateTimePlayed.format(DateTimeFormatter.ofPattern(MESSAGE_DATE_FORMAT));
    }

    @Override
    public String toString()
    {
        return String.format("%s%s\n%s%d\n%s%d\n%s%d\n%s%d\nScore: %d points\n",
                             DATE_LABEL, dateTimePlayed.format(FORMATTER),
                             GAMES_LABEL, numGamesPlayed,
                             FIRST_LABEL, numCorrectFirstAttempt,
                             SECOND_LABEL, numCorrectSecondAttempt,
                             INCORRECT_LABEL, numIncorrectTwoAttempts,
                             getScore());
    }

    /**
     * Appends a score to the end of a file, creating the file if needed.
     * Entries are separated by a blank line.
     *
     * @param score    the score to write
     * @param fileName the file to append to
     * @throws IOException if the file cannot be written
     */
    public static void appendScoreToFile(final Score  score,
                                         final String fileName) throws IOException
    {
        try(FileWriter writer = new FileWriter(fileName, StandardCharsets.UTF_8, true))
        {
            writer.write(score.toString());
            writer.write("\n");
        }
    }

    /**
     * Reads every score in a file, in the order they appear.
     *
     * @param fileName the file to read
     * @return the scores, or an empty list if the file does not exist or is empty
     * @throws IOException if the file cannot be read or is not in the expected format
     */
    public static List<Score> readScoresFromFile(final String fileName) throws IOException
    {
        final List<Score> scores;
        final File        file;

        scores = new ArrayList<>();
        file   = new File(fileName);

        if(!file.exists())
        {
            return scores;
        }

        try(BufferedReader reader = new BufferedReader(new FileReader(file, StandardCharsets.UTF_8)))
        {
            String line;

            line = reader.readLine();

            while(line != null)
            {
                line = line.trim();

                if(line.startsWith(DATE_LABEL))
                {
                    scores.add(readEntry(reader, line, fileName));
                }

                line = reader.readLine();
            }
        }

        return scores;
    }

    private static Score readEntry(final BufferedReader reader,
                                   final String         dateLine,
                                   final String         fileName) throws IOException
    {
        final LocalDateTime dateTime;
        final int           numGames;
        final int           numFirst;
        final int           numSecond;
        final int           numIncorrect;

        dateTime     = parseDateTime(getValue(dateLine, DATE_LABEL), fileName);
        numGames     = parseNumber(readValue(reader, GAMES_LABEL, fileName), fileName);
        numFirst     = parseNumber(readValue(reader, FIRST_LABEL, fileName), fileName);
        numSecond    = parseNumber(readValue(reader, SECOND_LABEL, fileName), fileName);
        numIncorrect = parseNumber(readValue(reader, INCORRECT_LABEL, fileName), fileName);

        try
        {
            return new Score(dateTime, numGames, numFirst, numSecond, numIncorrect);
        }
        catch(final IllegalArgumentException e)
        {
            /* e.g. a negative count typed into the file by hand */
            throw new IOException("A score in " + fileName + " is not valid: " + e.getMessage());
        }
    }

    private static String readValue(final BufferedReader reader,
                                    final String         label,
                                    final String         fileName) throws IOException
    {
        final String line;

        line = reader.readLine();

        if(line == null || !line.trim().startsWith(label))
        {
            throw new IOException("Expected \"" + label.trim() + "\" in " + fileName);
        }

        return getValue(line.trim(), label);
    }

    private static String getValue(final String line,
                                   final String label)
    {
        return line.substring(label.length()).trim();
    }

    private static int parseNumber(final String text,
                                   final String fileName) throws IOException
    {
        try
        {
            return Integer.parseInt(text);
        }
        catch(final NumberFormatException e)
        {
            throw new IOException("\"" + text + "\" is not a number in " + fileName);
        }
    }

    private static LocalDateTime parseDateTime(final String text,
                                               final String fileName) throws IOException
    {
        try
        {
            return LocalDateTime.parse(text, FORMATTER);
        }
        catch(final DateTimeParseException e)
        {
            throw new IOException("\"" + text + "\" is not a valid date and time in " + fileName);
        }
    }
}
