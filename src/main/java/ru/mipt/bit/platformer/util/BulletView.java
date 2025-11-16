package ru.mipt.bit.platformer.util;

import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.maps.tiled.TiledMapTileLayer;

/**
 * Представление пули для отображения
 */
public class BulletView extends GameObjectView {
    private final TiledMapTileLayer groundLayer;

    public BulletView(BulletModel model, TextureRegion graphics, TiledMapTileLayer groundLayer) {
        super(model, graphics, groundLayer);
        this.groundLayer = groundLayer;
        System.out.println("BulletView created for bullet at position: " + model.getCoordinates());
    }

    @Override
    public void update(float deltaTime) {
        BulletModel bulletModel = (BulletModel) model;
        bulletModel.update(deltaTime);
        updateRectanglePosition(groundLayer);
    }
}