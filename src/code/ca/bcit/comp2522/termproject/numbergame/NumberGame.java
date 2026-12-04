package ca.bcit.comp2522.termproject.numbergame;

import java.util.Optional;
import java.util.Random;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import ca.bcit.comp2522.termproject.FxToolkit;
import ca.bcit.comp2522.termproject.Playable;

/**
 * GUI game: 20 random numbers between 1 and 1000 are shown one at a time and
 * the player places each one in a slot of a 4 x 5 grid. The numbers must end up
 * in ascending order. The game is lost when a number has no valid slot left.
 *
 * Main runs on the console thread, so play() asks FxToolkit to open the
 * window on the JavaFX thread and to wait until it is closed before
 * returning to the menu.
 *
 * @author Connor Whitesell
 * @version 1.0
 */
public class NumberGame implements Playable
{
    private static final int    COLUMNS          = 5;
    private static final int    MIN_NUMBER       = 1;
    private static final int    MAX_NUMBER       = 1000;
    private static final String EMPTY_SLOT_TEXT  = "[ ]";
    private static final String WINDOW_TITLE     = "20-Number Challenge";
    private static final String INSTRUCTIONS     =
        "Place each number in a slot so the grid reads from smallest to largest, " +
        "left to right and top to bottom. A placed number cannot be moved.";

    private final Random               random;
    private final NumberBoard          board;
    private final NumberGameStatistics statistics;
    private final Button[]             buttons;
    private boolean                    gameInProgress;
    private int                        currentNumber;
    private Stage                      stage;
    private Label                      messageLabel;
    private Label                      statisticsLabel;

    /**
     * Builds a NumberGame with an empty board and no statistics.
     */
    public NumberGame()
    {
        random     = new Random();
        board      = new NumberBoard();
        statistics = new NumberGameStatistics();
        buttons    = new Button[NumberBoard.NUM_SLOTS];
    }

    @Override
    public void play()
    {
        FxToolkit.showAndWait(this::buildWindow);
    }

    /* runs on the JavaFX thread; FxToolkit shows the window */
    private Stage buildWindow()
    {
        final BorderPane root;
        final VBox       top;
        final Label      instructionLabel;

        messageLabel = new Label();
        messageLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        instructionLabel = new Label(INSTRUCTIONS);
        instructionLabel.setWrapText(true);
        instructionLabel.setMaxWidth(560);

        statisticsLabel = new Label(statistics.getSummary());
        statisticsLabel.setWrapText(true);
        statisticsLabel.setMaxWidth(560);

        top = new VBox(6, messageLabel, instructionLabel);
        top.setAlignment(Pos.CENTER);
        top.setPadding(new Insets(10, 10, 0, 10));

        root = new BorderPane();
        root.setTop(top);
        root.setCenter(buildGrid());
        root.setBottom(statisticsLabel);
        BorderPane.setAlignment(statisticsLabel, Pos.CENTER);
        BorderPane.setMargin(statisticsLabel, new Insets(0, 10, 10, 10));

        stage = new Stage();
        stage.setTitle(WINDOW_TITLE);
        stage.setScene(new Scene(root));
        stage.setOnShown(event -> startNewGame());
        stage.setOnHidden(event -> handleWindowHidden());

        return stage;
    }

    private GridPane buildGrid()
    {
        final GridPane grid;

        grid = new GridPane();
        grid.setHgap(6);
        grid.setVgap(6);
        grid.setPadding(new Insets(10));
        grid.setAlignment(Pos.CENTER);

        for(int i = 0; i < NumberBoard.NUM_SLOTS; i++)
        {
            final Button button;
            final int    slotIndex;

            slotIndex = i;
            button    = new Button(EMPTY_SLOT_TEXT);
            button.setPrefSize(110, 75);
            button.setStyle("-fx-font-size: 22px; -fx-font-weight: bold;");
            button.setOnAction(event -> handleSlotClick(slotIndex));

            buttons[i] = button;
            grid.add(button, i % COLUMNS, i / COLUMNS);
        }

        return grid;
    }

    private void startNewGame()
    {
        board.reset();
        updateButtons();
        gameInProgress = true;
        showNextNumber();
    }

    private void updateButtons()
    {
        for(int i = 0; i < NumberBoard.NUM_SLOTS; i++)
        {
            if(board.isEmpty(i))
            {
                buttons[i].setText(EMPTY_SLOT_TEXT);
            }
            else
            {
                buttons[i].setText(String.valueOf(board.getNumber(i)));
            }
        }
    }

    /* picks the next number; if it cannot be placed anywhere the game is lost */
    private void showNextNumber()
    {
        currentNumber = random.nextInt(MAX_NUMBER - MIN_NUMBER + 1) + MIN_NUMBER;

        if(board.hasValidPlacement(currentNumber))
        {
            messageLabel.setText("Next number: " + currentNumber + " - Select a slot.");
        }
        else
        {
            endGame(false);
        }
    }

    private void handleSlotClick(final int index)
    {
        if(!gameInProgress || !board.isEmpty(index))
        {
            /* clicks on filled slots are ignored */
            return;
        }

        if(board.place(index, currentNumber))
        {
            buttons[index].setText(String.valueOf(currentNumber));

            if(board.isFull())
            {
                endGame(true);
            }
            else
            {
                showNextNumber();
            }
        }
        else
        {
            messageLabel.setText("Next number: " + currentNumber + " - slot " + (index + 1) +
                                 " would break the order. Choose another slot.");
        }
    }

    private void endGame(final boolean won)
    {
        gameInProgress = false;
        statistics.recordGame(won, board.getNumPlaced());
        statisticsLabel.setText(statistics.getSummary());

        if(won)
        {
            messageLabel.setText("You won!");
        }
        else
        {
            messageLabel.setText("Impossible to place the next number: " + currentNumber);
        }

        showGameOverDialog(won);
    }

    private void showGameOverDialog(final boolean won)
    {
        final Alert                alert;
        final ButtonType           tryAgain;
        final ButtonType           quit;
        final Optional<ButtonType> choice;

        tryAgain = new ButtonType("Try Again", ButtonBar.ButtonData.OK_DONE);
        quit     = new ButtonType("Quit", ButtonBar.ButtonData.CANCEL_CLOSE);

        alert = new Alert(Alert.AlertType.INFORMATION);
        alert.initOwner(stage);
        alert.setTitle(won ? "You Won!" : "Game Over");
        alert.setHeaderText(null);
        alert.setContentText(buildGameOverMessage(won));
        alert.getButtonTypes().setAll(tryAgain, quit);

        choice = alert.showAndWait();

        if(choice.isPresent() && choice.get() == tryAgain)
        {
            startNewGame();
        }
        else
        {
            quitGame();
        }
    }

    private String buildGameOverMessage(final boolean won)
    {
        final String result;

        if(won)
        {
            result = "You won! All " + NumberBoard.NUM_SLOTS +
                     " numbers are in ascending order.";
        }
        else
        {
            result = "Game Over! Impossible to place the next number: " + currentNumber +
                     ". It does not fit in any remaining slot.";
        }

        return result + "\n\n" + statistics.getSummary() + "\n\nTry again?";
    }

    private void quitGame()
    {
        final Alert alert;

        alert = new Alert(Alert.AlertType.INFORMATION);
        alert.initOwner(stage);
        alert.setTitle("Final Statistics");
        alert.setHeaderText(null);
        alert.setContentText(statistics.getSummary());
        alert.showAndWait();

        stage.close();
    }

    /* runs when the window closes, whether by Quit or by the window's close button */
    private void handleWindowHidden()
    {
        if(statistics.getNumGamesPlayed() > 0)
        {
            System.out.println();
            System.out.println(statistics.getSummary());
        }
    }
}
