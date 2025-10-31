package ru.mipt.bit.platformer.util;

import com.badlogic.gdx.math.GridPoint2;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class RandomTankAITest {

    @Test
    public void testGetNextCommandWhenMoving() {
        Movable movable = mock(Movable.class);
        when(movable.isMovementComplete()).thenReturn(false);

        Field field = mock(Field.class);

        RandomTankAI ai = new RandomTankAI(movable, field);

        Command command = ai.getNextCommand();

        assertNull(command); // Не должно возвращать команду, пока танк движется
    }

    @Test
    public void testGetNextCommandAfterDelay() {
        Movable movable = mock(Movable.class);
        when(movable.isMovementComplete()).thenReturn(true);
        when(movable.getCoordinates()).thenReturn(new GridPoint2(1, 1));

        Field field = mock(Field.class);
        when(field.getWidth()).thenReturn(10);
        when(field.getHeight()).thenReturn(8);
        when(field.isPositionOccupied(any(GridPoint2.class))).thenReturn(false);

        RandomTankAI ai = new RandomTankAI(movable, field);

        // Имитируем задержку - вызываем много раз чтобы прошла задержка
        for (int i = 0; i < 120; i++) { // больше 60 кадров для надежности
            ai.getNextCommand(); // Это обновляет timeSinceLastDecision
        }

        Command command = ai.getNextCommand();
        assertNotNull(command);
    }
}