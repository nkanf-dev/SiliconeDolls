package dev.anvilcraft.rg.sd.util;

import dev.anvilcraft.rg.sd.entity.FakePlayer;
import net.minecraft.server.level.ServerPlayer;
import org.junit.jupiter.api.Test;
import org.objenesis.ObjenesisStd;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PlayerCapacityTest {
    private final ObjenesisStd objenesis = new ObjenesisStd();

    @Test
    void countsOnlyRealPlayers() {
        ServerPlayer realOne = objenesis.newInstance(ServerPlayer.class);
        ServerPlayer realTwo = objenesis.newInstance(ServerPlayer.class);
        FakePlayer fakeOne = objenesis.newInstance(FakePlayer.class);
        FakePlayer fakeTwo = objenesis.newInstance(FakePlayer.class);

        assertEquals(
            2,
            PlayerCapacity.countRealPlayers(List.of(fakeOne, realOne, fakeTwo, realTwo))
        );
    }

    @Test
    void handlesNoRealPlayers() {
        FakePlayer fake = objenesis.newInstance(FakePlayer.class);

        assertEquals(0, PlayerCapacity.countRealPlayers(List.of(fake)));
        assertEquals(0, PlayerCapacity.countRealPlayers(List.of()));
    }

    @Test
    void fourFakePlayersDoNotReduceEightRealSlots() {
        List<ServerPlayer> players = new ArrayList<>();
        for (int index = 0; index < 4; index++) {
            players.add(objenesis.newInstance(FakePlayer.class));
        }
        for (int index = 0; index < 8; index++) {
            players.add(objenesis.newInstance(ServerPlayer.class));
        }

        assertEquals(8, PlayerCapacity.countRealPlayers(players));
    }
}
