package dev.anvilcraft.rg.sd.compat.menu;

import lombok.Getter;

import java.util.List;

@Getter
public abstract class ButtonList {
    protected final List<Button> buttons;

    protected ButtonList(List<Button> buttons, boolean required) {
        this.buttons = buttons;
        if (required && !buttons.isEmpty()) {
            buttons.getFirst().turnOnWithoutFunction();
            for (Button button : buttons) {
                button.addTurnOffFunction(() -> {
                    if (isAllOff()) {
                        button.turnOnWithoutFunction();
                    }
                });
            }
        }
    }

    private boolean isAllOff() {
        return this.buttons.stream().noneMatch(Button::isOn);
    }
}
