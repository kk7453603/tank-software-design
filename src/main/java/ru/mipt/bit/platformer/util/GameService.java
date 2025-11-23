package ru.mipt.bit.platformer.util;

import com.badlogic.gdx.graphics.g2d.TextureRegion;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Сервис для управления игрой, создания уровней и AI
 */
@Service
public class GameService {
    private GameObjectFactory gameObjectFactory;
    private LevelGenerator levelGenerator;
    private GameField gameField;
    private TextureRegion bulletTextureRegion;

    private List<TankAI> aiTanks = new ArrayList<>();
    private InputHandler inputHandler;
    private TankModel playerTankModel;

    public void initializeDependencies(GameObjectFactory gameObjectFactory, LevelGenerator levelGenerator,
                                       GameField gameField, TextureRegion bulletTextureRegion) {
        this.gameObjectFactory = gameObjectFactory;
        this.levelGenerator = levelGenerator;
        this.gameField = gameField;
        this.bulletTextureRegion = bulletTextureRegion;
    }

    public void initializeLevel(boolean useRandomLevel, String levelFilePath) throws IOException {
        LevelGenerator.LevelData levelData;
        if (useRandomLevel) {
            levelData = levelGenerator.generateRandomLevel(5, 1);
        } else {
            levelData = levelGenerator.loadLevelFromFile(levelFilePath);
        }

        gameObjectFactory.clearLevel();

        // Создаем деревья
        for (var treePos : levelData.getTreePositions()) {
            gameObjectFactory.createTree(treePos);
        }

        // Создаем танки
        aiTanks.clear();
        playerTankModel = null;
        for (var aiTankPos : levelData.getAiTankPositions()) {
            var aiTankEntity = gameObjectFactory.createAITank(aiTankPos);
            var aiTankModel = (TankModel) aiTankEntity.getModel();
            var ai = new RandomTankAI(aiTankModel, gameField);
            aiTanks.add(ai);
        }

        // Создаем танк игрока
        if (levelData.getTankPosition() != null) {
            var playerEntity = gameObjectFactory.createPlayerTank(levelData.getTankPosition());
            playerTankModel = (TankModel) playerEntity.getModel();
        }

        // Создаем InputHandler
        inputHandler = new InputHandler(playerTankModel, gameField, bulletTextureRegion);
    }

    public List<TankAI> getAiTanks() {
        return aiTanks;
    }

    public InputHandler getInputHandler() {
        return inputHandler;
    }

    public TankModel getPlayerTankModel() {
        return playerTankModel;
    }

    public GameField getGameField() {
        return gameField;
    }
}
