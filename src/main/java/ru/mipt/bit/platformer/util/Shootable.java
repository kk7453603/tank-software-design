package ru.mipt.bit.platformer.util;

import com.badlogic.gdx.math.GridPoint2;

/**
 * Интерфейс для объектов, которые могут стрелять
 */
public interface Shootable {
    /**
     * Получить текущие координаты объекта
     * @return координаты объекта
     */
    GridPoint2 getCoordinates();
    
    /**
     * Получить направление, в которое объект сейчас смотрит
     * @return направление ориентации объекта
     */
    Direction getDirection();
}