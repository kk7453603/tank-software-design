package ru.mipt.bit.platformer.util;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.maps.MapRenderer;
import com.badlogic.gdx.maps.tiled.TiledMapTileLayer;
import com.badlogic.gdx.math.GridPoint2;

import java.util.ArrayList;
import java.util.List;

public class GameField implements Field {
    private final MapRenderer levelRenderer;
    private final TiledMapTileLayer groundLayer;
    private final List<GameEntity> gameEntities;
    private boolean showHealthBars = true;

    public GameField(MapRenderer levelRenderer, TiledMapTileLayer groundLayer) {
        this.levelRenderer = levelRenderer;
        this.groundLayer = groundLayer;
        this.gameEntities = new ArrayList<>();
    }

    public void addGameEntity(GameEntity gameEntity) {
        gameEntities.add(gameEntity);
    }

    public void renderLevel() {
        levelRenderer.render();
    }

    public void renderGameObjects(Batch batch) {
        for (GameEntity gameEntity : gameEntities) {
            gameEntity.render(batch);
        }
    }

    public void updateGameObjects(float deltaTime) {
        for (GameEntity gameEntity : gameEntities) {
            gameEntity.update(deltaTime);
        }
    }

    public TiledMapTileLayer getGroundLayer() {
        return groundLayer;
    }

    public List<GameEntity> getGameEntities() {
        return new ArrayList<>(gameEntities);
    }

    @Override
    public boolean isPositionOccupied(GridPoint2 position) {
        for (GameEntity gameEntity : gameEntities) {
            if (gameEntity.getModel() instanceof PositionOccupier) {
                PositionOccupier occupier = (PositionOccupier) gameEntity.getModel();
                if (occupier.occupiesPosition(position)) {
                    return true;
                }
            }
        }
        return false;
    }

    @Override
    public int getWidth() {
        return groundLayer.getWidth();
    }

    @Override
    public int getHeight() {
        return groundLayer.getHeight();
    }

    public void setShowHealthBars(boolean showHealthBars) {
        this.showHealthBars = showHealthBars;
        // Обновляем все декораторы танков
        for (GameEntity entity : gameEntities) {
            if (entity.getView() instanceof HealthBarDecorator) {
                ((HealthBarDecorator) entity.getView()).setShowHealth(showHealthBars);
            }
        }
    }

    public boolean isShowHealthBars() {
        return showHealthBars;
    }

    public void initializeLevel(LevelGenerator.LevelData levelData, Texture tankTexture, Texture treeTexture, TileMovement tileMovement) {
        // Очищаем существующие сущности
        gameEntities.clear();

        // Создаем танк игрока
        TankModel playerTankModel = new TankModel(levelData.getTankPosition(), 0.4f);
        TankView playerTankView = new TankView(playerTankModel, new TextureRegion(tankTexture), groundLayer, tileMovement);
        HealthBarDecorator playerTankDecorator = new HealthBarDecorator(playerTankView, playerTankModel, groundLayer);
        playerTankDecorator.setShowHealth(showHealthBars);
        GameEntity playerTankEntity = new GameEntity(playerTankModel, playerTankDecorator);
        addGameEntity(playerTankEntity);

        // Создаем AI танки
        for (GridPoint2 aiTankPos : levelData.getAiTankPositions()) {
            TankModel aiTankModel = new TankModel(aiTankPos, 0.4f);
            TankView aiTankView = new TankView(aiTankModel, new TextureRegion(tankTexture), groundLayer, tileMovement);
            HealthBarDecorator aiTankDecorator = new HealthBarDecorator(aiTankView, aiTankModel, groundLayer);
            aiTankDecorator.setShowHealth(showHealthBars);
            GameEntity aiTankEntity = new GameEntity(aiTankModel, aiTankDecorator);
            addGameEntity(aiTankEntity);
        }

        // Создаем деревья
        for (GridPoint2 treePos : levelData.getTreePositions()) {
            TreeModel treeModel = new TreeModel(treePos);
            TreeView treeView = new TreeView(treeModel, new TextureRegion(treeTexture), groundLayer);
            GameEntity treeEntity = new GameEntity(treeModel, treeView);
            addGameEntity(treeEntity);
        }
    }
}