package ru.mipt.bit.platformer.util;

/**
 * Интерфейс команды для паттерна Command
 */
public interface Command {
    boolean execute();
    void undo();
}