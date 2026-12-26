package io.papermc.paper.transforms.net.minecraft.world.level;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TickListChunk implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access resources", """
        import net.minecraft.server.MinecraftServer;
        """);
        source.insert("before TickListChunk/a(NBTTagList, Function<T, MinecraftKey>, Function<MinecraftKey, T>)", """
            private static final int MAX_TICK_DELAY = Integer.getInteger("paper.ticklist-max-tick-delay", -1).intValue(); // Paper - clean up broken entries

        """);
        source.replace("TickListChunk/a(NBTTagList, Function<T, MinecraftKey>, Function<MinecraftKey, T>)/call a", """
                        // Paper start - clean up broken entries
                        int delay = nbttagcompound.getInt("t");
                        if (MAX_TICK_DELAY > 0 && delay > MAX_TICK_DELAY) {
                            MinecraftServer.LOGGER.warn("Dropping tick for pos " + blockposition + ", tick delay " + delay);
                            continue;
                        }
                        list.add(new TickListChunk.a<>(t0, blockposition, delay, TickListPriority.a(nbttagcompound.getInt("p"))));
                        // Paper end - clean up broken entries
        """);
    }
}
