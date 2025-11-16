package ru.mipt.bit.platformer.util;

import com.badlogic.gdx.math.GridPoint2;

/**
 * Модель пули - объект, который движется в заданном направлении и исчезает при столкновении
 */
public class BulletModel extends GameObjectModel implements PositionOccupier {
    private final Direction direction;
    private final GameField gameField;
    private GameEntity bulletEntity;
    private boolean shouldRemove = false;
    private final int damage = 1; // Урон от пули

    public BulletModel(GridPoint2 startPosition, Direction direction, GameField gameField, GameEntity bulletEntity) {
        super(startPosition);
        this.direction = direction;
        this.gameField = gameField;
        this.bulletEntity = bulletEntity;
        this.rotation = direction.getRotation();
    }

    @Override
    public void update(float deltaTime) {
        if (shouldRemove) {
            return;
        }

        // Двигаемся на следующую клетку
        GridPoint2 nextPosition = direction.calculateNewPosition(coordinates);

        // Проверяем границы поля
        if (nextPosition.x < 0 || nextPosition.x >= gameField.getWidth() ||
            nextPosition.y < 0 || nextPosition.y >= gameField.getHeight()) {
            removeBullet();
            return;
        }

        // Проверяем коллизии с другими объектами
        for (GameEntity entity : gameField.getGameEntities()) {
            if (entity != bulletEntity && entity.getModel() instanceof PositionOccupier) {
                PositionOccupier occupier = (PositionOccupier) entity.getModel();
                if (occupier.occupiesPosition(nextPosition)) {
                    // Столкновение!
                    handleCollision(entity);
                    removeBullet();
                    return;
                }
            }
        }

        // Нет столкновений - двигаемся
        coordinates.set(nextPosition);
    }

    private void handleCollision(GameEntity collidedEntity) {
        GameObjectModel model = collidedEntity.getModel();

        if (model instanceof TankModel) {
            // Наносим урон танку
            TankModel tank = (TankModel) model;
            tank.takeDamage(damage);
            
            // Если танк уничтожен, удаляем его из игры
            if (!tank.isAlive()) {
                gameField.removeGameEntity(collidedEntity);
            }
        }
        // Другие типы объектов (деревья, другие пули) просто уничтожают пулю
    }

    private void removeBullet() {
        shouldRemove = true;
        gameField.removeGameEntity(bulletEntity);
    }

    public boolean shouldBeRemoved() {
        return shouldRemove;
    }

    @Override
    public boolean occupiesPosition(GridPoint2 position) {
        return coordinates.equals(position);
    }
    public void setBulletEntity(GameEntity bulletEntity) {
        this.bulletEntity = bulletEntity;
    }
}
