package ru.mipt.bit.platformer;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import com.badlogic.gdx.ApplicationListener;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.maps.MapRenderer;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TiledMapTileLayer;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;
import com.badlogic.gdx.math.GridPoint2;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.math.Rectangle;
import ru.mipt.bit.platformer.util.*;
import ru.mipt.bit.platformer.config.GameConfig;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import static com.badlogic.gdx.Input.Keys.*;
import static com.badlogic.gdx.graphics.GL20.GL_COLOR_BUFFER_BIT;
import static ru.mipt.bit.platformer.util.GdxGameUtils.*;

public class GameDesktopLauncher implements ApplicationListener {

    private Batch batch;

    private TiledMap level;
    private MapRenderer levelRenderer;
    private TileMovement tileMovement;

    private GameField gameField;
    private LevelGenerator levelGenerator;
    private GameObjectFactory gameObjectFactory;
    private GameService gameService;

    private boolean useRandomLevel = true; // true - случайный уровень, false - из файла
    private String levelFilePath = "src/main/resources/level.txt"; // путь к файлу уровня

    public GameDesktopLauncher(GameService gameService) {
        this.gameService = gameService;
    }

    @Override
    public void create() {
        batch = new SpriteBatch();

        // load level tiles
        level = new TmxMapLoader().load("level.tmx");
        levelRenderer = createSingleLayerMapRenderer(level, batch);
        TiledMapTileLayer groundLayer = getSingleLayer(level);
        tileMovement = new TileMovement(groundLayer, Interpolation.smooth);

        System.out.println("Ground layer size: " + groundLayer.getWidth() + "x" + groundLayer.getHeight());

        // Создаем игровое поле
        gameField = new GameField(levelRenderer, groundLayer);

        // Создаем генератор уровней
        levelGenerator = new LevelGenerator(groundLayer.getWidth(), groundLayer.getHeight());

        // Загружаем текстуры
        Texture tankTexture = new Texture("images/tank_blue.png");
        Texture treeTexture = new Texture("images/greenTree.png");
        Texture bulletTexture = new Texture("images/tank_bullet.png");
        TextureRegion bulletTextureRegion = new TextureRegion(bulletTexture);

        // Создаем фабрику объектов
        gameObjectFactory = new GameObjectFactory(gameField, tankTexture, treeTexture, bulletTexture, tileMovement);

        // Инициализируем зависимости GameService
        gameService.initializeDependencies(gameObjectFactory, levelGenerator, gameField, bulletTextureRegion);

        // Инициализируем уровень
        try {
            gameService.initializeLevel(useRandomLevel, levelFilePath);
        } catch (IOException e) {
            System.err.println("Ошибка при инициализации уровня: " + e.getMessage());
            e.printStackTrace();
        }
    }


    @Override
    public void render() {
        // clear the screen
        Gdx.gl.glClearColor(0f, 0f, 0.2f, 1f);
        Gdx.gl.glClear(GL_COLOR_BUFFER_BIT);

        // get time passed since the last render
        float deltaTime = Gdx.graphics.getDeltaTime();

        gameService.getInputHandler().handleInput(deltaTime);

        // Обработка AI танков
        for (TankAI ai : gameService.getAiTanks()) {
            ai.update(deltaTime);
            ai.getNextCommand();
        }

        gameService.getGameField().updateGameObjects(deltaTime);

        gameService.getGameField().renderLevel();

        batch.begin();

        gameService.getGameField().renderGameObjects(batch);

        batch.end();
    }

    @Override
    public void resize(int width, int height) {
        // do not react to window resizing
    }

    @Override
    public void pause() {
        // game doesn't get paused
    }

    @Override
    public void resume() {
        // game doesn't get paused
    }

    @Override
    public void dispose() {
        // dispose of all the native resources (classes which implement com.badlogic.gdx.utils.Disposable)
        level.dispose();
        batch.dispose();
    }

    public static void main(String[] args) {
        // Создаем Spring ApplicationContext
        ApplicationContext context = new AnnotationConfigApplicationContext(GameConfig.class);

        // Получаем GameService из контекста
        GameService gameService = context.getBean(GameService.class);

        Lwjgl3ApplicationConfiguration config = new Lwjgl3ApplicationConfiguration();
        // level width: 10 tiles x 128px, height: 8 tiles x 128px
        config.setWindowedMode(1280, 1024);
        new Lwjgl3Application(new GameDesktopLauncher(gameService), config);
    }

    public void setUseRandomLevel(boolean useRandomLevel) {
        this.useRandomLevel = useRandomLevel;
    }

    public void setLevelFilePath(String levelFilePath) {
        this.levelFilePath = levelFilePath;
    }

    public void reloadLevel() {
        // Перезагружаем уровень через GameService
        try {
            gameService.initializeLevel(useRandomLevel, levelFilePath);
        } catch (IOException e) {
            System.err.println("Не удалось загрузить уровень из файла: " + e.getMessage());
        }
    }
}
