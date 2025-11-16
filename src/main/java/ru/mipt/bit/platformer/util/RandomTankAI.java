package ru.mipt.bit.platformer.util;

import java.util.Random;

/**
 * AI-танк со случайным движением
 */
public class RandomTankAI implements TankAI {
    private final Movable movable;
    private final Field field;
    private final Random random;
    private final float decisionInterval = 0.5f; // секунды между принятием решений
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

        if (timeSinceLastDecision < decisionInterval) {
            return null; // Не время принимать новое решение
        }

        timeSinceLastDecision = 0f;

        // Случайно выбираем действие: движение или стрельба
        boolean shouldShoot = random.nextBoolean(); // 50% шанс стрельбы

        if (shouldShoot && movable instanceof Shootable) {
            // Стрельба
            Shootable shooter = (Shootable) movable;
            System.out.println("AI Tank at " + movable.getCoordinates() + " trying to shoot " + shooter.getDirection());
            ShootCommand shootCommand = new ShootCommand(shooter, (GameField) field, shooter.getDirection(), null, ((GameField) field).getGroundLayer());
            if (shootCommand.execute()) {
                System.out.println("AI Tank shot successfully");
                return shootCommand;
            } else {
                System.out.println("AI Tank shoot failed");
                // Если стрельба не удалась, попробуем двигаться
            }
        }

        // Выбираем случайное направление
        Direction[] directions = Direction.values();
        Direction randomDirection = directions[random.nextInt(directions.length)];

        System.out.println("AI Tank at " + movable.getCoordinates() + " trying to move " + randomDirection);

        // Создаем команду движения
        Command moveCommand = new MoveCommand(movable, field, randomDirection);

        // Если команда не может быть выполнена (столкновение, границы), возвращаем null
        if (!moveCommand.execute()) {
            System.out.println("AI Tank move failed - collision or boundary");
            return null;
        }

        System.out.println("AI Tank moved successfully to " + movable.getCoordinates());
        // Если движение прошло успешно, команда уже выполнена в TankModel
        return moveCommand;
    }

    public void update(float deltaTime) {
        timeSinceLastDecision += deltaTime;
    }
}