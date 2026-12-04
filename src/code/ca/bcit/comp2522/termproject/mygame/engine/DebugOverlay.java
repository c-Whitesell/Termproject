package ca.bcit.comp2522.termproject.mygame.engine;

import javafx.scene.control.Label;

/**
 * Developer information drawn over the game: frames per second, updates per
 * second, the current scale and the mouse position. Hidden until F3 is pressed.
 *
 * @author Connor Whitesell
 * @version 1.0
 */
public class DebugOverlay
{
    private final Label label;

    /**
     * Builds a hidden overlay.
     */
    public DebugOverlay()
    {
        label = new Label();
        label.setStyle("-fx-text-fill: #9fe870; -fx-font-family: 'Monospaced'; -fx-font-size: 14px;");
        label.setVisible(false);
    }

    /**
     * @return the node to add to the HUD
     */
    public Label getNode()
    {
        return label;
    }

    /**
     * Shows the overlay if it is hidden, or hides it if it is shown.
     */
    public void toggle()
    {
        label.setVisible(!label.isVisible());
    }

    /**
     * Refreshes the text. Does nothing while the overlay is hidden.
     *
     * @param performance   the frame and update counts
     * @param scale         real pixels per virtual pixel
     * @param mousePosition the mouse in virtual pixels
     */
    public void update(final PerformanceCounter performance,
                       final double             scale,
                       final Vector2            mousePosition)
    {
        if(label.isVisible())
        {
            label.setText(String.format("FPS %d   UPS %d   scale %.2f   mouse %s",
                                        performance.getFramesPerSecond(),
                                        performance.getTicksPerSecond(),
                                        scale,
                                        mousePosition));
        }
    }
}
