package ru.mipt.bit.platformer.util;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.GridPoint2;

/**
 * Фабрика для создания игровых объектов
 */
public class GameObjectFactory {
    private final GameField gameField;
    private final Texture tankTexture;
    private final Texture treeTexture;
    private final Texture bulletTexture;
    private final TileMovement tileMovement;

    public GameObjectFactory(GameField gameField, Texture tankTexture, Texture treeTexture,
                             Texture bulletTexture, TileMovement tileMovement) {
        this.gameField = gameField;
        this.tankTexture = tankTexture;
        this.treeTexture = treeTexture;
        this.bulletTexture = bulletTexture;
        this.tileMovement = tileMovement;
    }

    public GameEntity createPlayerTank(GridPoint2 position) {
        TankModel tankModel = new TankModel(position, 0.4f);
        TankView tankView = new TankView(tankModel, new TextureRegion(tankTexture), gameField.getGroundLayer(), tileMovement);
        GameEntity tankEntity = new GameEntity(tankModel, tankView);
        gameField.addGameEntity(tankEntity);
        return tankEntity;
    }

    public GameEntity createAITank(GridPoint2 position) {
        TankModel tankModel = new TankModel(position, 0.4f);
        TankView tankView = new TankView(tankModel, new TextureRegion(tankTexture), gameField.getGroundLayer(), tileMovement);
        GameEntity tankEntity = new GameEntity(tankModel, tankView);
        gameField.addGameEntity(tankEntity);
        return tankEntity;
    }

    public GameEntity createTree(GridPoint2 position) {
        TreeModel treeModel = new TreeModel(position);
        TreeView treeView = new TreeView(treeModel, new TextureRegion(treeTexture), gameField.getGroundLayer());
        GameEntity treeEntity = new GameEntity(treeModel, treeView);
        gameField.addGameEntity(treeEntity);
        return treeEntity;
    }

    public GameEntity createBullet(GridPoint2 position, Direction direction) {
        BulletModel bulletModel = new BulletModel(position, direction, gameField, null);
        BulletView bulletView = new BulletView(bulletModel, new TextureRegion(bulletTexture), gameField.getGroundLayer());
        GameEntity bulletEntity = new GameEntity(bulletModel, bulletView);
        bulletModel.setBulletEntity(bulletEntity);
        gameField.addGameEntity(bulletEntity);
        return bulletEntity;
    }

    public void clearLevel() {
        gameField.getGameEntities().clear();
    }
}
