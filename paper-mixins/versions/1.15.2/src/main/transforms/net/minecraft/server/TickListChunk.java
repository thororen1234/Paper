package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TickListChunk implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before TickListChunk/a(NBTTagList, Function<T, MinecraftKey>, Function<MinecraftKey, T>)", """
            private static final int MAX_TICK_DELAY = Integer.getInteger("paper.ticklist-max-tick-delay", -1).intValue(); // Paper - clean up broken entries

        """);
        source.replace("TickListChunk/a(NBTTagList, Function<T, MinecraftKey>, Function<MinecraftKey, T>)/call a", """
                        // Paper start - clean up broken entries
                        NextTickListEntry<T> pending = new NextTickListEntry<>(new BlockPosition(nbttagcompound.getInt("x"), nbttagcompound.getInt("y"), nbttagcompound.getInt("z")), t0, (long) nbttagcompound.getInt("t"), TickListPriority.a(nbttagcompound.getInt("p")));
                        long delay = pending.getTargetTick();
                        if (MAX_TICK_DELAY > 0 && delay > MAX_TICK_DELAY) {
                            MinecraftServer.LOGGER.warn("Dropping tick for pos " + pending.getPosition() + ", tick delay " + delay);
                            continue;
                        }
                        set.add(pending);
                        // Paper end - clean up broken entries
        """);
    }
}
