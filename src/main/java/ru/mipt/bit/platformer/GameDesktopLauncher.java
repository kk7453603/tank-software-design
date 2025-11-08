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

import static com.badlogic.gdx.Input.Keys.*;
import static com.badlogic.gdx.graphics.GL20.GL_COLOR_BUFFER_BIT;
import static ru.mipt.bit.platformer.util.GdxGameUtils.*;

public class GameDesktopLauncher implements ApplicationListener {

    private Batch batch;

    private TiledMap level;
    private MapRenderer levelRenderer;
    private TileMovement tileMovement;

    private GameField gameField;
    private TankModel tankModel;
    private TankView tankView;
    private GameEntity tankEntity;
    private TreeModel treeModel;
    private TreeView treeView;
    private GameEntity treeEntity;
    private InputHandler inputHandler;
    private ToggleHealthDisplayCommand toggleHealthCommand;

    private LevelGenerator levelGenerator;
    private boolean useRandomLevel = true; // true - случайный уровень, false - из файла
    private String levelFilePath = "src/main/resources/level.txt"; // путь к файлу уровня

    private List<TankAI> aiTanks = new ArrayList<>();
    private boolean showHealthBars = true;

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

        // Создаем генератор уровней (размер поля берем из groundLayer)
        int fieldWidth = groundLayer.getWidth();
        int fieldHeight = groundLayer.getHeight();
        levelGenerator = new LevelGenerator(fieldWidth, fieldHeight);

        System.out.println("Level generator created with size: " + fieldWidth + "x" + fieldHeight);
        System.out.println("useRandomLevel: " + useRandomLevel);
        System.out.println("levelFilePath: " + levelFilePath);

        // Генерируем или загружаем уровень
        LevelGenerator.LevelData levelData;
        if (useRandomLevel) {
            levelData = levelGenerator.generateRandomLevel(5, 1); // 5 деревьев, 1 AI танк
            System.out.println("Generated random level with " + levelData.getTreePositions().size() + " trees and " + levelData.getAiTankPositions().size() + " AI tanks");
        } else {
            try {
                levelData = levelGenerator.loadLevelFromFile(levelFilePath);
                System.out.println("Loaded level from file with " + levelData.getTreePositions().size() + " trees");
                System.out.println("Tank position: " + levelData.getTankPosition());
            } catch (IOException e) {
                // Если файл не найден, используем случайный уровень
                System.err.println("Не удалось загрузить уровень из файла: " + e.getMessage());
                levelData = levelGenerator.generateRandomLevel(5, 1);
            } catch (Exception e) {
                System.err.println("Ошибка при загрузке уровня: " + e.getMessage());
                e.printStackTrace();
                levelData = levelGenerator.generateRandomLevel(5, 1);
            }
        }

        // Загружаем текстуры
        Texture blueTankTexture = new Texture("images/tank_blue.png");
        Texture greenTreeTexture = new Texture("images/greenTree.png");

        // Инициализируем уровень
        gameField.initializeLevel(levelData, blueTankTexture, greenTreeTexture, tileMovement);
        gameField.setShowHealthBars(showHealthBars);

        // Получаем танк для обработчика ввода и создаем AI для остальных танков
        List<GameEntity> entities = gameField.getGameEntities();
        TankModel playerTankModel = null;
        aiTanks.clear();
        for (GameEntity entity : entities) {
            if (entity.getModel() instanceof TankModel) {
                TankModel tankModel = (TankModel) entity.getModel();
                if (playerTankModel == null) {
                    // Первый танк - игрок
                    playerTankModel = tankModel;
                } else {
                    // Остальные танки - AI
                    RandomTankAI ai = new RandomTankAI(tankModel, gameField);
                    aiTanks.add(ai);
                }
            }
        }

        // Обработчик ввода от пользователя
        inputHandler = new InputHandler(playerTankModel, gameField);

        // Команда для переключения отображения здоровья
        toggleHealthCommand = new ToggleHealthDisplayCommand(gameField);
    }

    @Override
    public void render() {
        // clear the screen
        Gdx.gl.glClearColor(0f, 0f, 0.2f, 1f);
        Gdx.gl.glClear(GL_COLOR_BUFFER_BIT);

        // get time passed since the last render
        float deltaTime = Gdx.graphics.getDeltaTime();

        inputHandler.handleInput(deltaTime);

        // Обработка клавиши L для переключения отображения здоровья
        if (Gdx.input.isKeyJustPressed(L)) {
            toggleHealthCommand.execute();
        }

        // Обработка AI танков
        for (TankAI ai : aiTanks) {
            ai.update(deltaTime);
            ai.getNextCommand();
        }

        gameField.updateGameObjects(deltaTime);

        gameField.renderLevel();

        batch.begin();

        gameField.renderGameObjects(batch);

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
        Lwjgl3ApplicationConfiguration config = new Lwjgl3ApplicationConfiguration();
        // level width: 10 tiles x 128px, height: 8 tiles x 128px
        config.setWindowedMode(1280, 1024);
        new Lwjgl3Application(new GameDesktopLauncher(), config);
    }

    public void setUseRandomLevel(boolean useRandomLevel) {
        this.useRandomLevel = useRandomLevel;
    }

    public void setLevelFilePath(String levelFilePath) {
        this.levelFilePath = levelFilePath;
    }

    public void reloadLevel() {
        // Перезагружаем уровень
        Texture blueTankTexture = new Texture("images/tank_blue.png");
        Texture greenTreeTexture = new Texture("images/greenTree.png");

        LevelGenerator.LevelData levelData;
        if (useRandomLevel) {
            levelData = levelGenerator.generateRandomLevel(5, 1);
        } else {
            try {
                levelData = levelGenerator.loadLevelFromFile(levelFilePath);
            } catch (IOException e) {
                System.err.println("Не удалось загрузить уровень из файла: " + e.getMessage());
                levelData = levelGenerator.generateRandomLevel(5, 1);
            }
        }

        gameField.initializeLevel(levelData, blueTankTexture, greenTreeTexture, tileMovement);

        // Обновляем ссылку на танк в inputHandler и AI танки
        List<GameEntity> entities = gameField.getGameEntities();
        TankModel playerTankModel = null;
        aiTanks.clear();
        for (GameEntity entity : entities) {
            if (entity.getModel() instanceof TankModel) {
                TankModel tankModel = (TankModel) entity.getModel();
                if (playerTankModel == null) {
                    // Первый танк - игрок
                    playerTankModel = tankModel;
                } else {
                    // Остальные танки - AI
                    RandomTankAI ai = new RandomTankAI(tankModel, gameField);
                    aiTanks.add(ai);
                }
            }
        }
        inputHandler = new InputHandler(playerTankModel, gameField);
    }
}
