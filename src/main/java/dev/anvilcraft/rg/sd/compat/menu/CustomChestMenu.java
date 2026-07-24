package dev.anvilcraft.rg.sd.compat.menu;

import net.minecraft.world.Container;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public abstract class CustomChestMenu implements Container {
    public final List<Map.Entry<Integer, Button>> buttons = new ArrayList<>();

    public void tick() {
        for (Map.Entry<Integer, Button> entry : this.buttons) {
            entry.getValue().checkButton(this, entry.getKey());
        }
    }

    public CustomChestMenu addButton(int slot, Button button) {
        if (slot >= 0 && slot < getContainerSize()) {
            this.buttons.add(Map.entry(slot, button));
        }
        return this;
    }
}
