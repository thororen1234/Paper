package io.papermc.paper.transforms.net.minecraft.world.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ChunkTickList implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("ChunkTickList/<init>(Function<T, ResourceLocation>, List<TickNextTickData<T>>, long)/minus", """
                    return new ChunkTickList.ScheduledTick<>(tickNextTickData.getType(), tickNextTickData.pos, (int)(tickNextTickData.triggerTick - startTime), tickNextTickData.priority); // Paper - decompile error
        """);
        source.insert("before ChunkTickList/create(ListTag, Function<T, ResourceLocation>, Function<ResourceLocation, T>)", """
            private static final int MAX_TICK_DELAY = Integer.getInteger("paper.ticklist-max-tick-delay", -1).intValue(); // Paper - clean up broken entries
        """);
        source.replace("after ChunkTickList/create(ListTag, Function<T, ResourceLocation>, Function<ResourceLocation, T>)/blockPos", "after ChunkTickList/create(ListTag, Function<T, ResourceLocation>, Function<ResourceLocation, T>)/call add", """
                        // Paper start - clean up broken entries
                        int delay = compoundTag.getInt("t");
                        if (MAX_TICK_DELAY > 0 && delay > MAX_TICK_DELAY) {
                            net.minecraft.server.MinecraftServer.LOGGER.warn("Dropping tick for pos " + blockPos + ", tick delay " + delay);
                            continue;
                        }
                        // Paper end - clean up broken entries
                        list.add(new ChunkTickList.ScheduledTick<>(object, blockPos, delay, TickPriority.byValue(compoundTag.getInt("p"))));
        """);
    }
}
