package dev.anvilcraft.rg.sd.tool;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.anvilcraft.rg.sd.SiliconeDolls;
import dev.anvilcraft.rg.sd.SiliconeDollsServerRules;
import dev.anvilcraft.rg.sd.entity.FakePlayer;
import dev.anvilcraft.rg.sd.entity.PlayerActionPack;
import dev.anvilcraft.rg.sd.util.IServerPlayerInjector;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

import java.util.Map;

public final class FakePlayerResident {
    private FakePlayerResident() {
    }

    public static @NotNull JsonObject save(Player player) {
        JsonObject state = new JsonObject();
        state.addProperty("dimension", player.level().dimension().identifier().toString());
        state.addProperty("x", player.getX());
        state.addProperty("y", player.getY());
        state.addProperty("z", player.getZ());
        state.addProperty("yaw", player.getYRot());
        state.addProperty("pitch", player.getXRot());
        if (player instanceof FakePlayer fakePlayer) {
            state.addProperty("gameMode", fakePlayer.gameMode.getGameModeForPlayer().getName());
            state.addProperty("flying", fakePlayer.getAbilities().flying);
        }
        if (SiliconeDollsServerRules.fakePlayerReloadAction) {
            PlayerActionPack actionPack = ((IServerPlayerInjector) player).getActionPack();
            state.add("actions", SiliconeDolls.GSON.toJsonTree(actionPack));
        }
        return state;
    }

    public static void load(Map.@NotNull Entry<String, JsonElement> entry, @NotNull MinecraftServer server) {
        String username = entry.getKey();
        JsonObject state = entry.getValue().getAsJsonObject();
        ServerLevel level = resolveLevel(server, state);
        Vec3 position = readPosition(server, level, state);
        Vec2 rotation = new Vec2(readFloat(state, "pitch", 0.0F), readFloat(state, "yaw", 0.0F));
        GameType gameType = GameType.byName(readString(state, "gameMode", GameType.SURVIVAL.getName()));
        boolean flying = state.has("flying") && state.get("flying").getAsBoolean();

        boolean created = FakePlayer.createFake(
            server,
            username,
            position,
            rotation,
            level,
            gameType,
            flying,
            fakePlayer -> {
                if (SiliconeDollsServerRules.fakePlayerReloadAction && state.has("actions")) {
                    PlayerActionPack actions = SiliconeDolls.GSON.fromJson(state.get("actions"), PlayerActionPack.class);
                    ((IServerPlayerInjector) fakePlayer).getActionPack().copyFrom(actions);
                }
            }
        );
        if (!created) {
            SiliconeDolls.LOGGER.error("Failed to restore resident fake player {}", username);
        }
    }

    private static @NotNull ServerLevel resolveLevel(@NotNull MinecraftServer server, @NotNull JsonObject state) {
        if (state.has("dimension")) {
            ResourceKey<Level> key = ResourceKey.create(
                Registries.DIMENSION,
                Identifier.parse(state.get("dimension").getAsString())
            );
            ServerLevel level = server.getLevel(key);
            if (level != null) {
                return level;
            }
            SiliconeDolls.LOGGER.warn("Resident dimension {} is unavailable; using overworld", key.identifier());
        }
        return server.overworld();
    }

    private static @NotNull Vec3 readPosition(
        @NotNull MinecraftServer server,
        @NotNull ServerLevel level,
        @NotNull JsonObject state
    ) {
        if (state.has("x") && state.has("y") && state.has("z")) {
            return new Vec3(
                state.get("x").getAsDouble(),
                state.get("y").getAsDouble(),
                state.get("z").getAsDouble()
            );
        }
        return Vec3.atBottomCenterOf(level.getRespawnData().pos());
    }

    private static float readFloat(JsonObject state, String key, float fallback) {
        return state.has(key) ? state.get(key).getAsFloat() : fallback;
    }

    private static String readString(JsonObject state, String key, String fallback) {
        return state.has(key) ? state.get(key).getAsString() : fallback;
    }
}
