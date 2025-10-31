package ru.mipt.bit.platformer.util;

import java.util.Random;

/**
 * AI-танк со случайным движением
 */
public class RandomTankAI implements TankAI {
    private final Movable movable;
    private final Field field;
    private final Random random;
    private final float decisionInterval = 2.0f; // секунды между принятием решений
    private float timeSinceLastDecision = 0f;

    public RandomTankAI(Movable movable, Field field) {
        this.movable = movable;
        this.field = field;
        this.random = new Random();
    }

    @Override
    public Command getNextCommand() {
        if (!movable.isMovementComplete()) {
            return null; // Танк еще движется, ждем завершения
        }

        timeSinceLastDecision += 1f/60f; // Приблизительно 60 FPS

        if (timeSinceLastDecision < decisionInterval) {
            return null; // Не время принимать новое решение
        }

        timeSinceLastDecision = 0f;

        // Выбираем случайное направление
        Direction[] directions = Direction.values();
        Direction randomDirection = directions[random.nextInt(directions.length)];

        // Создаем команду движения
        Command moveCommand = new MoveCommand(movable, field, randomDirection);

        // Если команда не может быть выполнена (столкновение, границы), возвращаем null
        if (!moveCommand.execute()) {
            return null;
        }

        // Если движение прошло успешно, команда уже выполнена в TankModel
        return moveCommand;
    }
}