package dev.anvilcraft.rg.sd.compat;

import com.mojang.authlib.GameProfile;
import dev.anvilcraft.rg.sd.SiliconeDolls;
import net.minecraft.core.UUIDUtil;
import net.minecraft.server.MinecraftServer;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class ProfileUtil {
    private ProfileUtil() {
    }

    public static @Nullable GameProfile resolve(
        @NotNull MinecraftServer server,
        @NotNull String name,
        boolean allowOffline
    ) {
        if (allowOffline) {
            return new GameProfile(UUIDUtil.createOfflinePlayerUUID(name), name);
        }
        try {
            GameProfile profile = server.services().profileResolver().fetchByName(name).orElse(null);
            if (profile != null) {
                return profile;
            }
        } catch (RuntimeException exception) {
            SiliconeDolls.LOGGER.warn("Profile lookup failed for {}", name, exception);
        }
        return null;
    }
}
