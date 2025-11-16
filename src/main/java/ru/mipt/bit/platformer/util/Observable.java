package ru.mipt.bit.platformer.util;

import java.util.ArrayList;
import java.util.List;

/**
 * Интерфейс наблюдаемого объекта для паттерна Наблюдатель
 */
public interface Observable {
    /**
     * Добавить наблюдателя
     * @param observer наблюдатель
     */
    void addObserver(Observer observer);

    /**
     * Удалить наблюдателя
     * @param observer наблюдатель
     */
    void removeObserver(Observer observer);

    /**
     * Уведомить всех наблюдателей об изменении
     * @param event тип события
     * @param data дополнительные данные
     */
    void notifyObservers(String event, Object data);
}