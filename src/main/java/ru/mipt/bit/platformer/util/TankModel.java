package ru.mipt.bit.platformer.util;

import com.badlogic.gdx.math.GridPoint2;
import java.util.Random;

public class TankModel extends GameObjectModel implements Movable, PositionOccupier {
    private GridPoint2 destinationCoordinates;
    private float movementProgress;
    private final float movementSpeed;
    private int health;

    public TankModel(GridPoint2 coordinates, float movementSpeed) {
        super(coordinates);
        this.destinationCoordinates = new GridPoint2(coordinates);
        this.movementProgress = 1f;
        this.movementSpeed = movementSpeed;
        this.health = new Random().nextInt(21) + 80; // Random health from 80 to 100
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

    public int getHealth() {
        return health;
    }

    public void setHealth(int health) {
        this.health = health;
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
}