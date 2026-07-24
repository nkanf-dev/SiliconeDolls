package dev.anvilcraft.rg.sd.compat;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.brigadier.context.CommandContext;
import dev.anvilcraft.rg.sd.SiliconeDolls;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.storage.LevelResource;
import org.jetbrains.annotations.NotNull;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Consumer;
import java.util.function.Function;

public final class JsonMapFile<K extends Comparable<K>, V> {
    public final Map<K, V> map = new TreeMap<>();
    private final String fileName;
    private final Function<String, K> keyCodec;
    private final Class<V> valueClass;
    private Gson gson = defaultBuilder().create();
    public MinecraftServer server;

    public JsonMapFile(String prefix, Function<String, K> keyCodec, Class<V> valueClass) {
        this.fileName = prefix + ".rg.json";
        this.keyCodec = keyCodec;
        this.valueClass = valueClass;
    }

    private static GsonBuilder defaultBuilder() {
        return new GsonBuilder()
            .setPrettyPrinting()
            .registerTypeHierarchyAdapter(Identifier.class, new IdentifierSerializer())
            .registerTypeHierarchyAdapter(ResourceKey.class, new DimensionKeySerializer());
    }

    public void setGson(@NotNull Consumer<GsonBuilder> customizer) {
        GsonBuilder builder = defaultBuilder();
        customizer.accept(builder);
        this.gson = builder.create();
    }

    public void init(@NotNull CommandContext<CommandSourceStack> context) {
        init(context.getSource().getServer());
    }

    public void init(@NotNull MinecraftServer currentServer) {
        if (this.server == currentServer) {
            return;
        }
        this.server = currentServer;
        File file = currentServer.getWorldPath(LevelResource.ROOT).resolve(this.fileName).toFile();
        try {
            if (!file.exists()) {
                save();
                return;
            }
            try (BufferedReader reader = Files.newBufferedReader(file.toPath(), StandardCharsets.UTF_8)) {
                JsonObject root = this.gson.fromJson(reader, JsonObject.class);
                this.map.clear();
                if (root != null) {
                    for (Map.Entry<String, JsonElement> entry : root.entrySet()) {
                        this.map.put(this.keyCodec.apply(entry.getKey()), this.gson.fromJson(entry.getValue(), this.valueClass));
                    }
                }
            }
        } catch (IOException exception) {
            SiliconeDolls.LOGGER.error("Failed to load {}", file, exception);
        }
    }

    public void save() {
        if (this.server == null) {
            return;
        }
        File file = this.server.getWorldPath(LevelResource.ROOT).resolve(this.fileName).toFile();
        try (BufferedWriter writer = Files.newBufferedWriter(file.toPath(), StandardCharsets.UTF_8)) {
            this.gson.toJson(this.map, writer);
        } catch (IOException exception) {
            SiliconeDolls.LOGGER.error("Failed to save {}", file, exception);
        }
    }
}
