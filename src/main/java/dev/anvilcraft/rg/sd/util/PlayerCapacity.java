package dev.anvilcraft.rg.sd.util;

import dev.anvilcraft.rg.sd.entity.FakePlayer;
import net.minecraft.server.level.ServerPlayer;

public final class PlayerCapacity {
    private PlayerCapacity() {
    }

    public static int countRealPlayers(Iterable<? extends ServerPlayer> players) {
        int count = 0;
        for (ServerPlayer player : players) {
            if (!(player instanceof FakePlayer)) {
                count++;
            }
        }
        return count;
    }
}
