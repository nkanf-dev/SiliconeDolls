package dev.anvilcraft.rg.sd.compat.menu;

import dev.anvilcraft.rg.sd.compat.TranslationUtil;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Style;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Items;

public final class AutoResetButton extends Button {
    public static final AutoResetButton NONE =
        new AutoResetButton("rolling_gate.chest_menu.button.none", Items.STAINED_GLASS_PANE.pick(DyeColor.RED));

    public AutoResetButton(String key) {
        this(key, Items.BARRIER);
    }

    public AutoResetButton(String key, Item item) {
        super(
            false,
            item,
            item,
            1,
            TranslationUtil.trans(key).withStyle(
                Style.EMPTY.withBold(true).withItalic(false).withColor(ChatFormatting.WHITE)
            ),
            TranslationUtil.trans(key).withStyle(
                Style.EMPTY.withBold(true).withItalic(false).withColor(ChatFormatting.WHITE)
            )
        );
        this.addTurnOnFunction(this::turnOffWithoutFunction);
    }
}
