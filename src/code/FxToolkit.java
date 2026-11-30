import java.util.function.Supplier;

import javafx.application.Platform;
import javafx.stage.Stage;
import javafx.stage.WindowEvent;

/**
 * Lets the console menu open JavaFX windows.
 *
 * JavaFX can only be started once per program, but the user may open the
 * NumberGame and MyGame windows many times from the menu. This class starts
 * the toolkit the first time a window is needed, keeps it running when a
 * window closes, and makes the console thread wait until the window it opened
 * has been closed, so that the menu only comes back afterwards.
 *
 * @author Connor Whitesell
 * @version 1.0
 */
public final class FxToolkit
{
    private static final Object LOCK;
    private static boolean      started;
    private static boolean      windowOpen;

    static
    {
        LOCK       = new Object();
        started    = false;
        windowOpen = false;
    }

    private FxToolkit()
    {
    }

    /**
     * Builds a window on the JavaFX thread, shows it, and waits until it is
     * closed. Must be called from the console thread: waiting on the JavaFX
     * thread would freeze the window being waited for.
     *
     * @param windowBuilder builds the stage to show; it runs on the JavaFX thread
     *                      and should not show the stage itself
     * @throws IllegalArgumentException if windowBuilder is null
     * @throws IllegalStateException    if called on the JavaFX thread
     */
    public static void showAndWait(final Supplier<Stage> windowBuilder)
    {
        if(windowBuilder == null)
        {
            throw new IllegalArgumentException("The window builder must not be null");
        }

        if(Platform.isFxApplicationThread())
        {
            throw new IllegalStateException("showAndWait must not be called on the JavaFX thread");
        }

        start();

        synchronized(LOCK)
        {
            windowOpen = true;
        }

        Platform.runLater(() -> openWindow(windowBuilder));
        waitForWindowToClose();
    }

    /**
     * Ends the JavaFX toolkit if it was started. Main calls this when the
     * program quits, otherwise the JavaFX thread would keep the program alive.
     */
    public static void shutdown()
    {
        if(started)
        {
            Platform.exit();
        }
    }

    private static void start()
    {
        if(!started)
        {
            Platform.startup(() -> { });
            // closing a window must not shut the toolkit down, because the
            // user may come back and open another window from the menu
            Platform.setImplicitExit(false);
            started = true;
        }
    }

    // runs on the JavaFX thread
    private static void openWindow(final Supplier<Stage> windowBuilder)
    {
        final Stage stage;

        try
        {
            stage = windowBuilder.get();
        }
        catch(final RuntimeException e)
        {
            System.out.println("The window could not be opened. " + e.getMessage());
            signalWindowClosed();
            return;
        }

        // runLater lets the window's own "hidden" handlers (such as printing
        // statistics) finish before the console menu is shown again
        stage.addEventHandler(WindowEvent.WINDOW_HIDDEN,
                              event -> Platform.runLater(FxToolkit::signalWindowClosed));
        stage.show();
    }

    private static void waitForWindowToClose()
    {
        synchronized(LOCK)
        {
            while(windowOpen)
            {
                try
                {
                    LOCK.wait();
                }
                catch(final InterruptedException e)
                {
                    Thread.currentThread().interrupt();
                    return;
                }
            }
        }
    }

    private static void signalWindowClosed()
    {
        synchronized(LOCK)
        {
            windowOpen = false;
            LOCK.notifyAll();
        }
    }
}
