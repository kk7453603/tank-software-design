package ru.mipt.bit.platformer.util;

/**
 * Интерфейс наблюдателя для паттерна Наблюдатель
 */
public interface Observer {
    /**
     * Метод, вызываемый при изменении наблюдаемого объекта
     * @param observable наблюдаемый объект
     * @param event тип события
     * @param data дополнительные данные
     */
    void update(Observable observable, String event, Object data);
}