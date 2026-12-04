package ca.bcit.comp2522.termproject.wordgame;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Random;
import java.util.Scanner;

import ca.bcit.comp2522.termproject.Playable;

/**
 * Terminal geography trivia game. A game is ten random questions of three
 * possible types, each with two attempts. Results accumulate over all of the
 * games played in one session and are saved to score.txt at the end.
 *
 * @author Connor Whitesell
 * @version 1.0
 */
public class WordGame implements Playable
{
    private static final String DATA_DIRECTORY       = "src/resources/countries";
    private static final String SCORE_FILE           = "score.txt";
    private static final int    QUESTIONS_PER_GAME   = 10;
    private static final int    NUM_QUESTION_TYPES   = 3;
    private static final int    CAPITAL_TO_COUNTRY   = 0;
    private static final int    COUNTRY_TO_CAPITAL   = 1;

    private final Scanner scanner;
    private final Random  random;
    private World         world;
    private int           numGamesPlayed;
    private int           numCorrectFirstAttempt;
    private int           numCorrectSecondAttempt;
    private int           numIncorrectTwoAttempts;

    /**
     * Builds a WordGame that reads the user's answers from a scanner.
     *
     * @param scanner the scanner on the console, shared with Main
     * @throws IllegalArgumentException if scanner is null
     */
    public WordGame(final Scanner scanner)
    {
        if(scanner == null)
        {
            throw new IllegalArgumentException("The scanner must not be null");
        }

        this.scanner = scanner;
        this.random  = new Random();
    }

    @Override
    public void play()
    {
        boolean playAgain;

        try
        {
            world = new World(DATA_DIRECTORY);
        }
        catch(final IOException e)
        {
            System.out.println("The country data could not be loaded. " + e.getMessage());
            return;
        }

        System.out.println();
        System.out.println("Welcome to the Word Game!");

        do
        {
            playOneGame();
            displayResults();
            playAgain = askToPlayAgain();
        }
        while(playAgain);

        saveSession();
    }

    private void playOneGame()
    {
        for(int questionNumber = 1; questionNumber <= QUESTIONS_PER_GAME; questionNumber++)
        {
            askQuestion(questionNumber);
        }

        numGamesPlayed++;
    }

    private void askQuestion(final int questionNumber)
    {
        final Country country;
        final int     questionType;
        final String  correctAnswer;

        country       = world.getRandomCountry(random);
        questionType  = random.nextInt(NUM_QUESTION_TYPES);
        correctAnswer = getCorrectAnswer(country, questionType);

        System.out.println();
        System.out.println("Question " + questionNumber + " of " + QUESTIONS_PER_GAME);
        printQuestion(country, questionType);

        recordAnswers(correctAnswer);
    }

    private static String getCorrectAnswer(final Country country,
                                           final int     questionType)
    {
        if(questionType == COUNTRY_TO_CAPITAL)
        {
            return country.getCapitalCityName();
        }

        return country.getName();
    }

    private void printQuestion(final Country country,
                               final int     questionType)
    {
        switch(questionType)
        {
            case CAPITAL_TO_COUNTRY:
                System.out.println("Which country has the capital city " +
                                   country.getCapitalCityName() + "?");
                break;

            case COUNTRY_TO_CAPITAL:
                System.out.println("What is the capital city of " + country.getName() + "?");
                break;

            default:
                printFactQuestion(country);
                break;
        }
    }

    private void printFactQuestion(final Country country)
    {
        final String[] facts;
        final String   fact;

        facts = country.getFacts();
        fact  = facts[random.nextInt(facts.length)];

        System.out.println("Which country is being described?");
        System.out.println("  \"" + fact + "\"");
    }

    private void recordAnswers(final String correctAnswer)
    {
        if(isCorrect(readAnswer("Your answer: "), correctAnswer))
        {
            System.out.println("CORRECT");
            numCorrectFirstAttempt++;
            return;
        }

        System.out.println("INCORRECT. You have one more try.");

        if(isCorrect(readAnswer("Your second answer: "), correctAnswer))
        {
            System.out.println("CORRECT");
            numCorrectSecondAttempt++;
        }
        else
        {
            System.out.println("INCORRECT");
            System.out.println("The correct answer was " + correctAnswer);
            numIncorrectTwoAttempts++;
        }
    }

    private String readAnswer(final String prompt)
    {
        System.out.print(prompt);

        return scanner.nextLine().trim();
    }

    /*
     * Letter case, spaces and punctuation are ignored, so that
     * "washington dc" matches "Washington, D.C.".
     */
    private static boolean isCorrect(final String guess,
                                     final String correctAnswer)
    {
        final String normalisedGuess;

        normalisedGuess = normalise(guess);

        return !normalisedGuess.isEmpty() &&
               normalisedGuess.equals(normalise(correctAnswer));
    }

    private static String normalise(final String text)
    {
        final StringBuilder result;

        result = new StringBuilder();

        for(int i = 0; i < text.length(); i++)
        {
            final char letter;

            letter = text.charAt(i);

            if(Character.isLetterOrDigit(letter))
            {
                result.append(Character.toLowerCase(letter));
            }
        }

        return result.toString();
    }

    private void displayResults()
    {
        System.out.println();
        System.out.println(pluralize(numGamesPlayed,
                                     "word game played",
                                     "word games played"));
        System.out.println(pluralize(numCorrectFirstAttempt,
                                     "correct answer on the first attempt",
                                     "correct answers on the first attempt"));
        System.out.println(pluralize(numCorrectSecondAttempt,
                                     "correct answer on the second attempt",
                                     "correct answers on the second attempt"));
        System.out.println(pluralize(numIncorrectTwoAttempts,
                                     "incorrect answer on two attempts each",
                                     "incorrect answers on two attempts each"));
    }

    private static String pluralize(final int    count,
                                    final String singular,
                                    final String plural)
    {
        if(count == 1)
        {
            return count + " " + singular;
        }

        return count + " " + plural;
    }

    private boolean askToPlayAgain()
    {
        while(true)
        {
            final String answer;

            System.out.println();
            System.out.print("Do you want to play again? (Yes/No): ");
            answer = scanner.nextLine().trim();

            if(answer.equalsIgnoreCase("Yes"))
            {
                return true;
            }

            if(answer.equalsIgnoreCase("No"))
            {
                return false;
            }

            System.out.println("Invalid entry. Please type Yes or No.");
        }
    }

    private void saveSession()
    {
        final Score current;

        current = new Score(LocalDateTime.now(),
                            numGamesPlayed,
                            numCorrectFirstAttempt,
                            numCorrectSecondAttempt,
                            numIncorrectTwoAttempts);

        try
        {
            final List<Score> previousScores;

            /* read before appending so that this session is not its own record */
            previousScores = Score.readScoresFromFile(SCORE_FILE);
            Score.appendScoreToFile(current, SCORE_FILE);
            displayHighScoreMessage(current, previousScores);
        }
        catch(final IOException e)
        {
            System.out.println("Your score could not be saved or checked. " + e.getMessage());
        }
    }

    private static void displayHighScoreMessage(final Score       current,
                                                final List<Score> previousScores)
    {
        final Score best;

        best = findBestScore(previousScores);

        if(best == null)
        {
            System.out.println(String.format("CONGRATULATIONS! You are the new high score " +
                                             "with an average of %.2f points per game; " +
                                             "there was no previous record",
                                             current.getAveragePointsPerGame()));
        }
        else if(current.getAveragePointsPerGame() > best.getAveragePointsPerGame())
        {
            System.out.println(String.format("CONGRATULATIONS! You are the new high score " +
                                             "with an average of %.2f points per game; " +
                                             "the previous record was %.2f points per game on %s",
                                             current.getAveragePointsPerGame(),
                                             best.getAveragePointsPerGame(),
                                             best.getDateAndTimeText()));
        }
        else
        {
            System.out.println(String.format("You did not beat the high score of " +
                                             "%.2f points per game from %s",
                                             best.getAveragePointsPerGame(),
                                             best.getDateAndTimeText()));
        }
    }

    /*
     * Returns the score with the highest average per game, or null if
     * there are no scores. On a tie the earlier score stays the record.
     */
    private static Score findBestScore(final List<Score> scores)
    {
        Score best;

        best = null;

        for(final Score score : scores)
        {
            if(best == null ||
               score.getAveragePointsPerGame() > best.getAveragePointsPerGame())
            {
                best = score;
            }
        }

        return best;
    }
}
