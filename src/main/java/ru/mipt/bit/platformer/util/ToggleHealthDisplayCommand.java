package ru.mipt.bit.platformer.util;

/**
 * Команда для переключения отображения полосок здоровья
 */
public class ToggleHealthDisplayCommand implements Command {
    private final GameField gameField;
    private boolean executed = false;

    public ToggleHealthDisplayCommand(GameField gameField) {
        this.gameField = gameField;
    }

    @Override
    public boolean execute() {
        boolean currentState = gameField.isShowHealthBars();
        gameField.setShowHealthBars(!currentState);
        executed = true;
        return true;
    }

    @Override
    public void undo() {
        if (!executed) {
            return;
        }

        boolean currentState = gameField.isShowHealthBars();
        gameField.setShowHealthBars(!currentState);
        executed = false;
    }
}