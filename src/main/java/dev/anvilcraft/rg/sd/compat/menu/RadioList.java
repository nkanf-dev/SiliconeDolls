package dev.anvilcraft.rg.sd.compat.menu;

import java.util.List;

public final class RadioList extends ButtonList {
    public RadioList(List<Button> buttons, boolean required) {
        super(buttons, required);
        for (Button selected : buttons) {
            selected.addTurnOnFunction(() -> buttons.stream()
                .filter(button -> button != selected)
                .forEach(Button::turnOffWithoutFunction));
        }
    }
}
