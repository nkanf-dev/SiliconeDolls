package dev.anvilcraft.rg.sd.compat;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import org.jetbrains.annotations.NotNull;

public final class TranslationUtil {
    private TranslationUtil() {
    }

    public static @NotNull MutableComponent trans(String key, Object... args) {
        return Component.translatable(key, args);
    }
}
