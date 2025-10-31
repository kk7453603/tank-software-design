package ru.mipt.bit.platformer.util;

/**
 * Интерфейс для AI-управления танками
 */
public interface TankAI {
    Command getNextCommand();
    void update(float deltaTime);
}