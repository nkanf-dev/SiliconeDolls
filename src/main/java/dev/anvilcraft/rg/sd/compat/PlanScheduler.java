package dev.anvilcraft.rg.sd.compat;

import dev.anvilcraft.rg.sd.SiliconeDolls;
import net.minecraft.server.MinecraftServer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Consumer;

@EventBusSubscriber(modid = SiliconeDolls.MODID)
public final class PlanScheduler {
    private static final Map<Long, Collection<Consumer<MinecraftServer>>> TASKS = new TreeMap<>();

    private PlanScheduler() {
    }

    public static void addPlan(long gameTime, Consumer<MinecraftServer> consumer) {
        TASKS.computeIfAbsent(gameTime, ignored -> new ArrayList<>()).add(consumer);
    }

    @SubscribeEvent
    public static void onServerTick(@NotNull ServerTickEvent.Post event) {
        long gameTime = event.getServer().overworld().getGameTime();
        Iterator<Map.Entry<Long, Collection<Consumer<MinecraftServer>>>> iterator = TASKS.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<Long, Collection<Consumer<MinecraftServer>>> entry = iterator.next();
            if (entry.getKey() > gameTime) {
                break;
            }
            iterator.remove();
            entry.getValue().forEach(task -> task.accept(event.getServer()));
        }
    }
}
