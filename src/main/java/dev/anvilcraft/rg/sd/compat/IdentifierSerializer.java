package dev.anvilcraft.rg.sd.compat;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.NotNull;

import java.lang.reflect.Type;

public final class IdentifierSerializer implements JsonSerializer<Identifier>, JsonDeserializer<Identifier> {
    @Override
    public Identifier deserialize(@NotNull JsonElement json, Type type, JsonDeserializationContext context)
        throws JsonParseException {
        return Identifier.parse(json.getAsString());
    }

    @Override
    public JsonElement serialize(@NotNull Identifier identifier, Type type, JsonSerializationContext context) {
        return new JsonPrimitive(identifier.toString());
    }
}
