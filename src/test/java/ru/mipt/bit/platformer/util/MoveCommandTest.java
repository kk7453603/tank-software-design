package ru.mipt.bit.platformer.util;

import com.badlogic.gdx.math.GridPoint2;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class MoveCommandTest {

    @Test
    public void testExecuteSuccessfulMove() {
        // Создаем mock объекты
        Movable movable = mock(Movable.class);
        when(movable.getCoordinates()).thenReturn(new GridPoint2(1, 1));
        when(movable.isMovementComplete()).thenReturn(true);

        Field field = mock(Field.class);
        when(field.getWidth()).thenReturn(10);
        when(field.getHeight()).thenReturn(8);
        when(field.isPositionOccupied(any(GridPoint2.class))).thenReturn(false);

        MoveCommand command = new MoveCommand(movable, field, Direction.UP);

        boolean result = command.execute();

        assertTrue(result);
        verify(movable).moveTo(new GridPoint2(1, 2), Direction.UP);
    }

    @Test
    public void testExecuteBoundaryCheck() {
        // Танк на краю поля пытается выйти за границы
        Movable movable = mock(Movable.class);
        when(movable.getCoordinates()).thenReturn(new GridPoint2(0, 0));

        Field field = mock(Field.class);
        when(field.getWidth()).thenReturn(10);
        when(field.getHeight()).thenReturn(8);

        MoveCommand command = new MoveCommand(movable, field, Direction.LEFT);

        boolean result = command.execute();

        assertFalse(result);
        verify(movable, never()).moveTo(any(GridPoint2.class), any(Direction.class));
    }

    @Test
    public void testExecuteCollisionCheck() {
        Movable movable = mock(Movable.class);
        when(movable.getCoordinates()).thenReturn(new GridPoint2(1, 1));

        Field field = mock(Field.class);
        when(field.getWidth()).thenReturn(10);
        when(field.getHeight()).thenReturn(8);
        when(field.isPositionOccupied(new GridPoint2(1, 2))).thenReturn(true); // позиция занята

        MoveCommand command = new MoveCommand(movable, field, Direction.UP);

        boolean result = command.execute();

        assertFalse(result);
        verify(movable, never()).moveTo(any(GridPoint2.class), any(Direction.class));
    }

    @Test
    public void testExecuteCurrentPositionOccupied() {
        Movable movable = mock(Movable.class);
        when(movable.getCoordinates()).thenReturn(new GridPoint2(1, 1));

        Field field = mock(Field.class);
        when(field.getWidth()).thenReturn(10);
        when(field.getHeight()).thenReturn(8);
        when(field.isPositionOccupied(new GridPoint2(1, 1))).thenReturn(true); // текущая позиция занята другим танком

        MoveCommand command = new MoveCommand(movable, field, Direction.UP);

        boolean result = command.execute();

        assertFalse(result);
        verify(movable, never()).moveTo(any(GridPoint2.class), any(Direction.class));
    }

    @Test
    public void testExecuteAlreadyExecuted() {
        Movable movable = mock(Movable.class);
        Field field = mock(Field.class);

        MoveCommand command = new MoveCommand(movable, field, Direction.UP);
        command.execute(); // первый раз

        boolean result = command.execute(); // второй раз

        assertFalse(result);
    }

    @Test
    public void testUndo() {
        Movable movable = mock(Movable.class);
        when(movable.getCoordinates()).thenReturn(new GridPoint2(1, 1));

        Field field = mock(Field.class);
        when(field.getWidth()).thenReturn(10);
        when(field.getHeight()).thenReturn(8);
        when(field.isPositionOccupied(any(GridPoint2.class))).thenReturn(false);

        MoveCommand command = new MoveCommand(movable, field, Direction.UP);
        command.execute();

        command.undo();

        verify(movable).moveTo(new GridPoint2(1, 0), Direction.DOWN); // противоположное направление
    }
}