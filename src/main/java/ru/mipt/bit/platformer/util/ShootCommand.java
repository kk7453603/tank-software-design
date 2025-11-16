package ru.mipt.bit.platformer.util;

import com.badlogic.gdx.math.GridPoint2;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.maps.tiled.TiledMapTileLayer;

/**
 * Команда для стрельбы танка
 */
public class ShootCommand implements Command {
    private final Shootable shooter;
    private final GameField gameField;
    private final Direction direction;
    private final TextureRegion bulletTexture;
    private final TiledMapTileLayer groundLayer;
    private boolean executed = false;

    public ShootCommand(Shootable shooter, GameField gameField, Direction direction, TextureRegion bulletTexture, TiledMapTileLayer groundLayer) {
        this.shooter = shooter;
        this.gameField = gameField;
        this.direction = direction;
        this.bulletTexture = bulletTexture;
        this.groundLayer = groundLayer;
    }

    public ShootCommand(Shootable shooter, GameField gameField, Direction direction) {
        this.shooter = shooter;
        this.gameField = gameField;
        this.direction = direction;
        this.bulletTexture = null;
        this.groundLayer = null;
    }

    @Override
    public boolean execute() {
        if (executed) {
            return false;
        }

        GridPoint2 shooterPos = shooter.getCoordinates();
        GridPoint2 bulletStartPos = direction.calculateNewPosition(shooterPos);

        // Проверка границ поля
        int fieldWidth = gameField.getWidth();
        int fieldHeight = gameField.getHeight();

        if (bulletStartPos.x < 0 || bulletStartPos.x >= fieldWidth ||
            bulletStartPos.y < 0 || bulletStartPos.y >= fieldHeight) {
            return false; // Выход за границы поля
        }

        // Создаем пулю и добавляем в игровой мир
        System.out.println("Creating bullet at position: " + bulletStartPos + " direction: " + direction);
        BulletModel bulletModel = new BulletModel(bulletStartPos, direction, gameField, null);
        System.out.println("BulletModel created, creating BulletView...");
        // Создаем простую текстуру для пули (пока что используем заглушку)
        TextureRegion bulletGraphics = bulletTexture != null ? new TextureRegion(bulletTexture) : null;
        BulletView bulletView = new BulletView(bulletModel, bulletGraphics, groundLayer != null ? groundLayer : gameField.getGroundLayer());
        System.out.println("BulletView created, creating GameEntity...");
        GameEntity bulletEntity = new GameEntity(bulletModel, bulletView);
        bulletModel.setBulletEntity(bulletEntity);
        System.out.println("GameEntity created, adding to game field...");
        gameField.addGameEntity(bulletEntity);
        System.out.println("Bullet successfully added to game field");

        executed = true;
        return true;
    }

    @Override
    public void undo() {
        if (!executed) {
            return;
        }

        // Отмена стрельбы - нужно удалить пулю, если она еще существует
        // Это сложнее реализовать, так как пуля могла уже двигаться
        // Пока просто помечаем команду как невыполненную
        executed = false;
    }
}