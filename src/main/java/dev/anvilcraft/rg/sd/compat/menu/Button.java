package dev.anvilcraft.rg.sd.compat.menu;

import dev.anvilcraft.rg.sd.compat.TranslationUtil;
import lombok.Getter;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.world.Container;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

@Getter
public class Button {
    public static final String RG_CLEAR = "SiliconeDollsButton";
    private boolean initialized;
    private boolean flag;
    private final ItemStack onItem;
    private final ItemStack offItem;
    private final List<Runnable> turnOnTasks = new ArrayList<>();
    private final List<Runnable> turnOffTasks = new ArrayList<>();

    public Button(boolean defaultState, int itemCount, Component onText, Component offText) {
        this(defaultState, Items.BARRIER, Items.STRUCTURE_VOID, itemCount, onText, offText);
    }

    public Button(boolean defaultState, Component onText, Component offText) {
        this(defaultState, Items.BARRIER, Items.STRUCTURE_VOID, 1, onText, offText);
    }

    public Button(boolean defaultState, String key) {
        this(
            defaultState,
            Items.BARRIER,
            Items.STRUCTURE_VOID,
            1,
            TranslationUtil.trans(key, TranslationUtil.trans("rolling_gate.chest_menu.button.on"))
                .withStyle(Style.EMPTY.withBold(true).withItalic(false).withColor(ChatFormatting.GREEN)),
            TranslationUtil.trans(key, TranslationUtil.trans("rolling_gate.chest_menu.button.off"))
                .withStyle(Style.EMPTY.withBold(true).withItalic(false).withColor(ChatFormatting.RED))
        );
    }

    public Button(boolean defaultState, Item onItem, Item offItem, int itemCount, Component onText, Component offText) {
        this.flag = defaultState;
        CompoundTag marker = new CompoundTag();
        marker.putBoolean(RG_CLEAR, true);
        this.onItem = new ItemStack(onItem, itemCount);
        this.onItem.set(DataComponents.CUSTOM_DATA, CustomData.of(marker));
        this.onItem.set(DataComponents.CUSTOM_NAME, onText);
        this.offItem = new ItemStack(offItem, itemCount);
        this.offItem.set(DataComponents.CUSTOM_DATA, CustomData.of(marker.copy()));
        this.offItem.set(DataComponents.CUSTOM_NAME, offText);
    }

    public void checkButton(@NotNull Container container, int slot) {
        if (!this.initialized) {
            updateButton(container, slot);
            this.initialized = true;
        }
        if (container.getItem(slot).isEmpty()) {
            this.flag = !this.flag;
            (this.flag ? this.turnOnTasks : this.turnOffTasks).forEach(Runnable::run);
        }
        updateButton(container, slot);
    }

    private void updateButton(@NotNull Container container, int slot) {
        ItemStack current = container.getItem(slot);
        if (current.isEmpty() || current.is(this.onItem.getItem()) || current.is(this.offItem.getItem())) {
            container.setItem(slot, (this.flag ? this.onItem : this.offItem).copy());
        }
    }

    public Button addTurnOnFunction(Runnable task) {
        this.turnOnTasks.add(task);
        return this;
    }

    public Button addTurnOffFunction(Runnable task) {
        this.turnOffTasks.add(task);
        return this;
    }

    public void turnOnWithoutFunction() {
        this.flag = true;
    }

    public void turnOffWithoutFunction() {
        this.flag = false;
    }

    public boolean isOn() {
        return this.flag;
    }
}
