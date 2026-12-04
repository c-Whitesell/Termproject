package ca.bcit.comp2522.termproject.mygame.engine;

import java.util.ArrayList;
import java.util.List;
import javafx.geometry.Point2D;
import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.scene.Cursor;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCombination;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.stage.Screen;
import javafx.stage.Stage;

import ca.bcit.comp2522.termproject.mygame.attacks.BossDataException;
import ca.bcit.comp2522.termproject.mygame.attacks.BossDefinition;
import ca.bcit.comp2522.termproject.mygame.attacks.BossLibrary;
import ca.bcit.comp2522.termproject.mygame.attacks.BossLoader;
import ca.bcit.comp2522.termproject.mygame.combat.CircularArena;
import ca.bcit.comp2522.termproject.mygame.combat.GameWorld;
import ca.bcit.comp2522.termproject.mygame.graphics.Renderer;
import ca.bcit.comp2522.termproject.mygame.graphics.SpriteLoader;
import ca.bcit.comp2522.termproject.mygame.progression.SaveFile;

/**
 * The MyGame window: builds the stage, scales the 1280 x 720 virtual screen
 * to fit it, and passes keyboard and mouse events to InputState.
 *
 * The window has two layers, both centred:
 * - a Canvas, where Renderer draws the arena and everything in it
 * - a HUD layer of normal JavaFX nodes (health bars, the hotbar, labels),
 *   laid out in virtual coordinates
 *
 * When the window changes size, both layers are scaled by the same amount:
 * the largest scale at which 1280 x 720 still fits. The space left over is
 * black bars (letterboxing), so the game is never stretched out of shape.
 *
 * @author Connor Whitesell
 * @version 1.0
 */
public class GameWindow
{
    private static final double ASPECT_RATIO      = (double) GameConfig.VIRTUAL_WIDTH /
                                                    GameConfig.VIRTUAL_HEIGHT;
    private static final double HUD_MARGIN        = 12.0;
    private static final double HINT_WIDTH        = 420.0;
    private static final String HINT_TEXT         =
        "WASD move \u00b7 Mouse aim \u00b7 1-6 abilities \u00b7 Space dodge\n" +
        "F11 fullscreen \u00b7 F3 debug \u00b7 Esc pause / back";
    private static final String HINT_STYLE        =
        "-fx-text-fill: #6f7a91; -fx-font-size: 13px; -fx-text-alignment: right;";
    private static final String FULLSCREEN_HINT   = "Press F11 to leave fullscreen";

    private final Stage        stage;
    private final StackPane    root;
    private final Canvas       canvas;
    private final Pane         hudLayer;
    private final InputState   input;
    private final Renderer     renderer;
    private final DebugOverlay debugOverlay;
    private final GameSession  session;
    private final GameLoop     loop;

    /**
     * Builds the window without showing it. The game loop starts when the
     * window is shown and stops when it is closed.
     *
     * @param title the window title
     * @throws IllegalArgumentException if title is null
     */
    public GameWindow(final String title)
    {
        final CircularArena        arena;
        final List<BossDefinition> gauntlet;
        final Scene                scene;
        final double               startWidth;

        if(title == null)
        {
            throw new IllegalArgumentException("The title must not be null");
        }

        canvas       = new Canvas(GameConfig.VIRTUAL_WIDTH, GameConfig.VIRTUAL_HEIGHT);
        input        = new InputState();
        debugOverlay = new DebugOverlay();
        arena        = GameWorld.createStandardArena();
        gauntlet     = loadGauntlet(arena);
        renderer     = new Renderer(canvas, SpriteLoader.loadAll(GameConfig.SPRITE_FOLDER, spriteNames(gauntlet)));
        session      = new GameSession(arena, gauntlet, new SaveFile(GameConfig.SAVE_FILE),
                                       this::closeStage,
                                       this::switchFullscreen);
        loop         = new GameLoop(session, input, renderer, debugOverlay);
        hudLayer     = buildHudLayer();

        root = new StackPane(canvas, hudLayer);
        root.setStyle("-fx-background-color: black;");

        startWidth = chooseStartWidth();
        scene      = new Scene(root, startWidth, startWidth / ASPECT_RATIO, Color.BLACK);
        scene.setCursor(Cursor.CROSSHAIR);

        stage = new Stage();
        stage.setTitle(title);
        stage.setScene(scene);
        stage.setMinWidth(GameConfig.MIN_WINDOW_WIDTH);
        stage.setMinHeight(GameConfig.MIN_WINDOW_HEIGHT);
        /* Esc belongs to the game, so only F11 leaves fullscreen */
        stage.setFullScreenExitKeyCombination(KeyCombination.NO_MATCH);
        stage.setFullScreenExitHint(FULLSCREEN_HINT);

        root.widthProperty().addListener((property, oldWidth, newWidth) -> updateScale());
        root.heightProperty().addListener((property, oldHeight, newHeight) -> updateScale());
        connectInput(scene);

        /* the saved fullscreen setting applies once the window is open */
        stage.setOnShown(event ->
        {
            stage.setFullScreen(session.getSave().isFullscreen());
            loop.start();
        });
        stage.setOnHidden(event -> loop.stop());

        updateScale();
    }

    /**
     * @return the stage, ready to be shown
     */
    public Stage getStage()
    {
        return stage;
    }

    /*
     * Loads every boss in the gauntlet from its data file. If a file is
     * missing or broken, the problem is printed and the built-in Training
     * Sentinel takes that boss's place, so the game still runs.
     */
    private static List<BossDefinition> loadGauntlet(final CircularArena arena)
    {
        final List<BossDefinition> bosses;

        bosses = new ArrayList<>();

        for(final String file : GameConfig.GAUNTLET_FILES)
        {
            try
            {
                bosses.add(BossLoader.loadFile(file, arena));
            }
            catch(final BossDataException e)
            {
                System.out.println("A boss could not be loaded: " + e.getMessage());
                System.out.println("Using the Training Sentinel in its place.");

                bosses.add(BossLibrary.createTrainingSentinel(arena));
            }
        }

        return bosses;
    }

    /* given to the session; only called once the stage exists */
    private void closeStage()
    {
        stage.close();
    }

    /* given to the session; only called once the stage exists */
    private void switchFullscreen(final boolean fullscreen)
    {
        stage.setFullScreen(fullscreen);
    }

    /* the player's sprite plus every boss's, if it has one */
    private static List<String> spriteNames(final List<BossDefinition> gauntlet)
    {
        final List<String> names;

        names = new ArrayList<>();
        names.add(GameConfig.PLAYER_SPRITE);

        for(final BossDefinition boss : gauntlet)
        {
            if(!boss.getSprite().isEmpty())
            {
                names.add(boss.getSprite());
            }
        }

        return names;
    }

    private Pane buildHudLayer()
    {
        final Pane  layer;
        final Label hint;

        hint = new Label(HINT_TEXT);
        hint.setStyle(HINT_STYLE);
        hint.setAlignment(Pos.TOP_RIGHT);
        hint.setPrefWidth(HINT_WIDTH);
        hint.relocate(GameConfig.VIRTUAL_WIDTH - HINT_WIDTH - HUD_MARGIN, HUD_MARGIN);

        debugOverlay.getNode().relocate(HUD_MARGIN, HUD_MARGIN);

        hint.setMouseTransparent(true);
        debugOverlay.getNode().setMouseTransparent(true);

        layer = new Pane(session.getUiNode(), hint, debugOverlay.getNode());
        layer.setMinSize(GameConfig.VIRTUAL_WIDTH, GameConfig.VIRTUAL_HEIGHT);
        layer.setPrefSize(GameConfig.VIRTUAL_WIDTH, GameConfig.VIRTUAL_HEIGHT);
        layer.setMaxSize(GameConfig.VIRTUAL_WIDTH, GameConfig.VIRTUAL_HEIGHT);
        /* clicks on empty parts of the HUD reach the scene; menu buttons still work */
        layer.setPickOnBounds(false);

        return layer;
    }

    /* as big as possible, up to 1280 x 720, while fitting on the screen */
    private static double chooseStartWidth()
    {
        final Rectangle2D screen;
        final double      widthLimit;
        final double      heightLimit;

        screen      = Screen.getPrimary().getVisualBounds();
        widthLimit  = screen.getWidth() * GameConfig.START_SCREEN_SHARE;
        heightLimit = screen.getHeight() * GameConfig.START_SCREEN_SHARE * ASPECT_RATIO;

        return Math.max(GameConfig.MIN_WINDOW_WIDTH,
                        Math.min(GameConfig.VIRTUAL_WIDTH, Math.min(widthLimit, heightLimit)));
    }

    /*
     * Picks the largest scale at which the virtual screen fits the window,
     * then resizes the canvas and scales the HUD to match. Both layers are
     * centred by the StackPane, so the leftover space becomes black bars.
     */
    private void updateScale()
    {
        final double scale;

        scale = Math.min(root.getWidth() / GameConfig.VIRTUAL_WIDTH,
                         root.getHeight() / GameConfig.VIRTUAL_HEIGHT);

        if(scale <= 0.0)
        {
            /* the window has not been laid out yet */
            return;
        }

        /* whole pixels avoid blurry edges on the canvas */
        canvas.setWidth(Math.floor(GameConfig.VIRTUAL_WIDTH * scale));
        canvas.setHeight(Math.floor(GameConfig.VIRTUAL_HEIGHT * scale));

        hudLayer.setScaleX(scale);
        hudLayer.setScaleY(scale);

        renderer.setScale(scale);
    }

    private void connectInput(final Scene scene)
    {
        scene.addEventHandler(KeyEvent.KEY_PRESSED, this::handleKeyPressed);
        scene.addEventHandler(KeyEvent.KEY_RELEASED, event -> input.keyReleased(event.getCode()));
        scene.addEventHandler(MouseEvent.MOUSE_MOVED, this::handleMouse);
        scene.addEventHandler(MouseEvent.MOUSE_DRAGGED, this::handleMouse);

        stage.focusedProperty().addListener((property, wasFocused, isFocused) ->
        {
            if(!isFocused)
            {
                input.releaseAll();
            }
        });
    }

    /* window keys are handled here; every key is also passed on to the game */
    private void handleKeyPressed(final KeyEvent event)
    {
        final KeyCode key;

        key = event.getCode();

        if(key == Controls.TOGGLE_FULLSCREEN)
        {
            stage.setFullScreen(!stage.isFullScreen());
        }
        else if(key == Controls.TOGGLE_DEBUG)
        {
            debugOverlay.toggle();
        }
        else if(key == Controls.BACK)
        {
            session.handleBack();
        }

        input.keyPressed(key);
        event.consume();
    }

    /* converts the mouse from window pixels to virtual pixels */
    private void handleMouse(final MouseEvent event)
    {
        final Point2D onCanvas;

        onCanvas = canvas.sceneToLocal(event.getSceneX(), event.getSceneY());

        input.mouseMoved(new Vector2(onCanvas.getX() / renderer.getScale(),
                                     onCanvas.getY() / renderer.getScale()));
    }
}
