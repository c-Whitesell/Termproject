package ca.bcit.comp2522.termproject.mygame.ui;

import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.layout.HBox;

import ca.bcit.comp2522.termproject.mygame.engine.GameSession;
import ca.bcit.comp2522.termproject.mygame.progression.SaveData;

/**
 * Change the volume, fullscreen and whether damage numbers are shown.
 * Changes apply straight away and are saved when leaving the screen.
 *
 * @author Connor Whitesell
 * @version 1.0
 */
public class SettingsScreen extends MenuScreen
{
    private static final double PANEL_WIDTH  = 520.0;
    private static final double PANEL_Y      = 180.0;
    private static final double SLIDER_WIDTH = 300.0;
    private static final double MAX_VOLUME   = 100.0;
    private static final String CHECK_STYLE  = UiStyles.TEXT;

    private final GameSession session;
    private final Slider      volume;
    private final Label       volumeText;
    private final CheckBox    fullscreen;
    private final CheckBox    damageNumbers;
    private boolean           refreshing;

    /**
     * Builds the screen, hidden.
     *
     * @param session the session the screen belongs to
     * @throws IllegalArgumentException if session is null
     */
    public SettingsScreen(final GameSession session)
    {
        super(PANEL_WIDTH, PANEL_Y);

        if(session == null)
        {
            throw new IllegalArgumentException("The session must not be null");
        }

        this.session       = session;
        this.volume        = new Slider(0.0, MAX_VOLUME, SaveData.DEFAULT_VOLUME);
        this.volumeText    = UiStyles.label("", UiStyles.TEXT);
        this.fullscreen    = new CheckBox("Fullscreen (F11 also switches)");
        this.damageNumbers = new CheckBox("Show damage numbers");
        this.refreshing    = false;

        volume.setPrefWidth(SLIDER_WIDTH);
        volume.setFocusTraversable(false);
        volume.valueProperty().addListener((property, oldValue, newValue) -> changed());

        fullscreen.setStyle(CHECK_STYLE);
        fullscreen.setFocusTraversable(false);
        fullscreen.setOnAction(event -> changed());

        damageNumbers.setStyle(CHECK_STYLE);
        damageNumbers.setFocusTraversable(false);
        damageNumbers.setOnAction(event -> changed());

        getPanel().getChildren().addAll(UiStyles.label("Settings", UiStyles.TITLE),
                                        new HBox(10.0, UiStyles.label("Volume", UiStyles.TEXT), volume, volumeText),
                                        fullscreen,
                                        damageNumbers,
                                        UiStyles.button("Back", session::closeSettings));
    }

    @Override
    protected void refresh()
    {
        final SaveData save;

        refreshing = true;
        save       = session.getSave();

        volume.setValue(save.getVolume());
        fullscreen.setSelected(save.isFullscreen());
        damageNumbers.setSelected(save.isShowDamageNumbers());
        volumeText.setText(String.valueOf(save.getVolume()));

        refreshing = false;
    }

    /* copies the controls into the save data and applies them at once */
    private void changed()
    {
        final SaveData save;

        if(refreshing)
        {
            return;
        }

        save = session.getSave();
        save.setVolume((int) Math.round(volume.getValue()));
        save.setFullscreen(fullscreen.isSelected());
        save.setShowDamageNumbers(damageNumbers.isSelected());
        volumeText.setText(String.valueOf(save.getVolume()));

        session.applySettings();
    }
}
