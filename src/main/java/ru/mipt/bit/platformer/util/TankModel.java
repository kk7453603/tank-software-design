package ru.mipt.bit.platformer.util;

import com.badlogic.gdx.math.GridPoint2;

public class TankModel extends GameObjectModel implements Movable, PositionOccupier, Shootable {
    private GridPoint2 destinationCoordinates;
    private float movementProgress;
    private final float movementSpeed;
    private int health = 3; // Жизни танка

    public TankModel(GridPoint2 coordinates, float movementSpeed) {
        super(coordinates);
        this.destinationCoordinates = new GridPoint2(coordinates);
        this.movementProgress = 1f;
        this.movementSpeed = movementSpeed;
    }

    @Override
    public void update(float deltaTime) {
        movementProgress = GdxGameUtils.continueProgress(movementProgress, deltaTime, movementSpeed);
        if (GdxGameUtils.isEqual(movementProgress, 1f)) {
            coordinates.set(destinationCoordinates);
        }
    }

    @Override
    public boolean canMoveTo(GridPoint2 newPosition) {
        return !newPosition.equals(destinationCoordinates) || GdxGameUtils.isEqual(movementProgress, 1f);
    }

    @Override
    public void moveTo(GridPoint2 newPosition, Direction direction) {
        if (GdxGameUtils.isEqual(movementProgress, 1f)) {
            this.destinationCoordinates.set(newPosition);
            this.movementProgress = 0f;
            this.rotation = direction.getRotation();
        }
    }

    @Override
    public boolean isMovementComplete() {
        return GdxGameUtils.isEqual(movementProgress, 1f);
    }

    @Override
    public GridPoint2 getCoordinates() {
        return new GridPoint2(coordinates);
    }

    public GridPoint2 getDestinationCoordinates() {
        return new GridPoint2(destinationCoordinates);
    }

    public float getMovementProgress() {
        return movementProgress;
    }

    @Override
    public boolean occupiesPosition(GridPoint2 position) {
        // Танк занимает текущую позицию
        if (coordinates.equals(position)) {
            return true;
        }
        // Во время движения танк также занимает целевую позицию
        if (!isMovementComplete() && destinationCoordinates.equals(position)) {
            return true;
        }
        return false;
    }

    // Методы для работы с жизнями
    public void takeDamage(int damage) {
        health -= damage;
        if (health < 0) {
            health = 0;
        }
    }

    public boolean isAlive() {
        return health > 0;
    }

    public int getHealth() {
        return health;
    }

    @Override
    public Direction getDirection() {
        // Определяем направление на основе rotation
        for (Direction dir : Direction.values()) {
            if (dir.getRotation() == this.rotation) {
                return dir;
            }
        }
        return Direction.UP; // По умолчанию
    }
}