package ru.mipt.bit.platformer.util;

import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.maps.tiled.TiledMapTileLayer;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;

/**
 * Декоратор для отображения полоски здоровья над объектом
 */
public class HealthBarDecorator extends GameObjectView {
    private final GameObjectView decoratedView;
    private final TankModel tankModel;
    private boolean showHealth = true;
    private Texture healthBarTexture;

    public HealthBarDecorator(GameObjectView decoratedView, TankModel tankModel, TiledMapTileLayer groundLayer) {
        super(tankModel, decoratedView.graphics, groundLayer);
        this.decoratedView = decoratedView;
        this.tankModel = tankModel;
        createHealthBarTexture();
    }

    private void createHealthBarTexture() {
        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(Color.WHITE);
        pixmap.fill();
        healthBarTexture = new Texture(pixmap);
        pixmap.dispose();
    }

    @Override
    public void update(float deltaTime) {
        decoratedView.update(deltaTime);
        // Синхронизируем позицию декоратора с декорируемым объектом
        this.rectangle.set(decoratedView.getRectangle());
    }

    @Override
    public void render(Batch batch) {
        // Сначала рендерим декорируемый объект
        decoratedView.render(batch);

        // Затем рендерим полоску здоровья, если включено
        if (showHealth) {
            renderHealthBar(batch);
        }
    }

    private void renderHealthBar(Batch batch) {
        int health = tankModel.getHealth();
        float healthPercentage = Math.max(0, Math.min(1, health / 100.0f));

        // Размеры полоски здоровья
        float barWidth = 32f;
        float barHeight = 4f;
        float barX = rectangle.x + (rectangle.width - barWidth) / 2;
        float barY = rectangle.y + rectangle.height + 2;

        // Фон полоски (серый)
        batch.setColor(Color.GRAY);
        batch.draw(healthBarTexture, barX, barY, barWidth, barHeight);

        // Полоска здоровья (зеленый для здоровья, красный для повреждений)
        Color healthColor = healthPercentage > 0.5f ? Color.GREEN : (healthPercentage > 0.25f ? Color.YELLOW : Color.RED);
        batch.setColor(healthColor);
        batch.draw(healthBarTexture, barX, barY, barWidth * healthPercentage, barHeight);

        // Сброс цвета
        batch.setColor(Color.WHITE);
    }

    public void setShowHealth(boolean showHealth) {
        this.showHealth = showHealth;
    }

    public boolean isShowHealth() {
        return showHealth;
    }

    @Override
    public GameObjectModel getModel() {
        return decoratedView.getModel();
    }

    public void dispose() {
        if (healthBarTexture != null) {
            healthBarTexture.dispose();
        }
    }
}