package ru.mipt.bit.platformer.util;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.maps.MapRenderer;
import com.badlogic.gdx.maps.tiled.TiledMapTileLayer;
import com.badlogic.gdx.math.GridPoint2;

import java.util.ArrayList;
import java.util.List;

public class GameField implements Field, Observable {
    private final MapRenderer levelRenderer;
    private final TiledMapTileLayer groundLayer;
    private final List<GameEntity> gameEntities;
    private final List<Observer> observers = new ArrayList<>();

    public GameField(MapRenderer levelRenderer, TiledMapTileLayer groundLayer) {
        this.levelRenderer = levelRenderer;
        this.groundLayer = groundLayer;
        this.gameEntities = new ArrayList<>();
    }

    public void addGameEntity(GameEntity gameEntity) {
        gameEntities.add(gameEntity);
        System.out.println("Added GameEntity to game field: " + gameEntity.getModel().getClass().getSimpleName() + " at " + gameEntity.getModel().getCoordinates());
        notifyObservers("entity_added", gameEntity);
    }

    public void removeGameEntity(GameEntity gameEntity) {
        if (gameEntities.remove(gameEntity)) {
            notifyObservers("entity_removed", gameEntity);
        }
    }

    public void renderLevel() {
        levelRenderer.render();
    }

    public void renderGameObjects(Batch batch) {
        for (GameEntity gameEntity : gameEntities) {
            gameEntity.render(batch);
            if (gameEntity.getModel() instanceof BulletModel) {
                System.out.println("Rendering bullet at position: " + gameEntity.getModel().getCoordinates());
            }
        }
    }

    public void updateGameObjects(float deltaTime) {
        // Создаем копию списка для безопасной итерации
        List<GameEntity> entitiesToRemove = new ArrayList<>();
        for (GameEntity gameEntity : new ArrayList<>(gameEntities)) {
            gameEntity.update(deltaTime);
            // Проверяем, нужно ли удалить объект (например, пулю)
            if (gameEntity.getModel() instanceof BulletModel) {
                BulletModel bullet = (BulletModel) gameEntity.getModel();
                if (bullet.shouldBeRemoved()) {
                    entitiesToRemove.add(gameEntity);
                }
            }
        }
        // Удаляем объекты после итерации
        for (GameEntity entity : entitiesToRemove) {
            removeGameEntity(entity);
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

    public void initializeLevel(LevelGenerator.LevelData levelData, Texture tankTexture, Texture treeTexture, Texture bulletTexture, TileMovement tileMovement) {
        // Очищаем существующие сущности
        gameEntities.clear();

        // Создаем танк игрока
        TankModel playerTankModel = new TankModel(levelData.getTankPosition(), 0.4f);
        TankView playerTankView = new TankView(playerTankModel, new TextureRegion(tankTexture), groundLayer, tileMovement);
        GameEntity playerTankEntity = new GameEntity(playerTankModel, playerTankView);
        addGameEntity(playerTankEntity);

        // Создаем AI танки
        for (GridPoint2 aiTankPos : levelData.getAiTankPositions()) {
            TankModel aiTankModel = new TankModel(aiTankPos, 0.4f);
            TankView aiTankView = new TankView(aiTankModel, new TextureRegion(tankTexture), groundLayer, tileMovement);
            GameEntity aiTankEntity = new GameEntity(aiTankModel, aiTankView);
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

    // Методы паттерна Наблюдатель
    @Override
    public void addObserver(Observer observer) {
        observers.add(observer);
    }

    @Override
    public void removeObserver(Observer observer) {
        observers.remove(observer);
    }

    @Override
    public void notifyObservers(String event, Object data) {
        for (Observer observer : observers) {
            observer.update(this, event, data);
        }
    }
}