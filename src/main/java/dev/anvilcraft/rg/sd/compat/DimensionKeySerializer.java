package dev.anvilcraft.rg.sd.compat;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

import java.lang.reflect.Type;

public final class DimensionKeySerializer
    implements JsonSerializer<ResourceKey<Level>>, JsonDeserializer<ResourceKey<Level>> {
    @Override
    public ResourceKey<Level> deserialize(@NotNull JsonElement json, Type type, JsonDeserializationContext context)
        throws JsonParseException {
        return ResourceKey.create(Registries.DIMENSION, Identifier.parse(json.getAsString()));
    }

    @Override
    public JsonElement serialize(@NotNull ResourceKey<Level> key, Type type, JsonSerializationContext context) {
        return new JsonPrimitive(key.identifier().toString());
    }
}
