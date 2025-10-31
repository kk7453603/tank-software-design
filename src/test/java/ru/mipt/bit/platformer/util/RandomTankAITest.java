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
    public void testGetNextCommandTooSoon() {
        Movable movable = mock(Movable.class);
        when(movable.isMovementComplete()).thenReturn(true);

        Field field = mock(Field.class);

        RandomTankAI ai = new RandomTankAI(movable, field);

        // Первый вызов должен вернуть команду
        Command command1 = ai.getNextCommand();
        assertNotNull(command1);

        // Второй вызов сразу должен вернуть null (слишком рано)
        Command command2 = ai.getNextCommand();
        assertNull(command2);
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

        // Имитируем задержку
        for (int i = 0; i < 60; i++) { // 60 кадров ~ 1 секунда
            ai.getNextCommand(); // Это обновляет timeSinceLastDecision
        }

        Command command = ai.getNextCommand();
        assertNotNull(command);
    }

    @Test
    public void testCommandExecution() {
        Movable movable = mock(Movable.class);
        when(movable.isMovementComplete()).thenReturn(true);
        when(movable.getCoordinates()).thenReturn(new GridPoint2(1, 1));

        Field field = mock(Field.class);
        when(field.getWidth()).thenReturn(10);
        when(field.getHeight()).thenReturn(8);
        when(field.isPositionOccupied(any(GridPoint2.class))).thenReturn(false);

        RandomTankAI ai = new RandomTankAI(movable, field);

        Command command = ai.getNextCommand();

        assertNotNull(command);
        assertTrue(command instanceof MoveCommand);

        boolean executed = command.execute();
        assertTrue(executed);
        verify(movable).moveTo(any(GridPoint2.class), any(Direction.class));
    }
}