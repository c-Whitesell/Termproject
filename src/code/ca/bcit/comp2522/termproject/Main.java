package ca.bcit.comp2522.termproject;

import java.util.Scanner;

import ca.bcit.comp2522.termproject.mygame.MyGame;
import ca.bcit.comp2522.termproject.numbergame.NumberGame;
import ca.bcit.comp2522.termproject.wordgame.WordGame;

/**
 * Terminal menu that launches the games.
 *
 * @author Connor Whitesell
 * @version 1.0
 */
public class Main
{
    private static final char WORD_GAME_CHOICE   = 'W';
    private static final char NUMBER_GAME_CHOICE = 'N';
    private static final char MY_GAME_CHOICE     = 'M';
    private static final char QUIT_CHOICE        = 'Q';
    private static final char INVALID_CHOICE     = '?';

    /**
     * Runs the menu until the user chooses to quit.
     *
     * @param args not used
     */
    public static void main(final String[] args)
    {
        final Scanner scanner;
        boolean       keepRunning;

        scanner     = new Scanner(System.in);
        keepRunning = true;

        while(keepRunning)
        {
            displayMenu();
            keepRunning = handleChoice(readChoice(scanner), scanner);
        }

        FxToolkit.shutdown();
        System.out.println("Goodbye!");
        scanner.close();
    }

    private static void displayMenu()
    {
        System.out.println();
        System.out.println("Press W to play the Word game.");
        System.out.println("Press N to play the Number game.");
        System.out.println("Press M to play the " + MyGame.TITLE + " game.");
        System.out.println("Press Q to quit.");
    }

    private static char readChoice(final Scanner scanner)
    {
        final String line;

        System.out.print("Your choice: ");
        line = scanner.nextLine().trim();

        if(line.length() == 1)
        {
            return Character.toUpperCase(line.charAt(0));
        }

        return INVALID_CHOICE;
    }

    /**
     * Carries out one menu choice.
     *
     * @return false if the program should end, true otherwise
     */
    private static boolean handleChoice(final char choice,
                                        final Scanner scanner)
    {
        switch(choice)
        {
            case WORD_GAME_CHOICE:
                launch(new WordGame(scanner));
                return true;

            case NUMBER_GAME_CHOICE:
                launch(new NumberGame());
                return true;

            case MY_GAME_CHOICE:
                launch(new MyGame());
                return true;

            case QUIT_CHOICE:
                return false;

            default:
                System.out.println("Invalid choice. Please enter W, N, M or Q.");
                return true;
        }
    }

    /*
     * Starts whichever game was chosen. Every game is used only through the
     * Playable interface, so this works for any of them.
     */
    private static void launch(final Playable game)
    {
        game.play();
    }
}
