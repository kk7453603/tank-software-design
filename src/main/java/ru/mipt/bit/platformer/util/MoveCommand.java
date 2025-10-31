package ru.mipt.bit.platformer.util;

import com.badlogic.gdx.math.GridPoint2;

/**
 * Команда для движения танка
 */
public class MoveCommand implements Command {
    private final Movable movable;
    private final Field field;
    private final Direction direction;
    private final GridPoint2 newPosition;
    private boolean executed = false;

    public MoveCommand(Movable movable, Field field, Direction direction) {
        this.movable = movable;
        this.field = field;
        this.direction = direction;
        this.newPosition = direction.calculateNewPosition(movable.getCoordinates());
    }

    @Override
    public boolean execute() {
        if (executed) {
            return false;
        }

        // Проверка границ уровня
        int fieldWidth = field.getWidth();
        int fieldHeight = field.getHeight();

        if (newPosition.x < 0 || newPosition.x >= fieldWidth || 
            newPosition.y < 0 || newPosition.y >= fieldHeight) {
            return false; // Выход за границы уровня
        }

        // Проверка коллизий (включая текущую и целевую позиции)
        if (field.isPositionOccupied(newPosition) || 
            field.isPositionOccupied(movable.getCoordinates())) {
            return false; // Позиция занята
        }

        movable.moveTo(newPosition, direction);
        executed = true;
        return true;
    }

    @Override
    public void undo() {
        if (!executed) {
            return;
        }
        
        // Для отмены возвращаемся в исходную позицию
        // Исходная позиция - это позиция, из которой двигались
        // Нет, это неправильно. newPosition - это куда двигались, direction - направление движения
        // Так что originalPosition должна быть newPosition минус direction
        // Например, если двигались UP из (1,1) в (1,2), то originalPosition = (1,1)
        
        // Правильный расчет: originalPosition = newPosition - direction
        GridPoint2 originalPosition = new GridPoint2(
            newPosition.x - (int)direction.getDirection().x,
            newPosition.y - (int)direction.getDirection().y
        );
        
        Direction oppositeDirection = getOppositeDirection(direction);
        movable.moveTo(originalPosition, oppositeDirection);
        executed = false;
    }

    private Direction getOppositeDirection(Direction direction) {
        switch (direction) {
            case UP: return Direction.DOWN;
            case DOWN: return Direction.UP;
            case LEFT: return Direction.RIGHT;
            case RIGHT: return Direction.LEFT;
            default: return direction;
        }
    }
}