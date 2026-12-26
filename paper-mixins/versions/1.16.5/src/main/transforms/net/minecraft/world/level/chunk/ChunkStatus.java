package io.papermc.paper.transforms.net.minecraft.world.level.chunk;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ChunkStatus implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("ChunkStatus/call getSaveData", """
                    if (worldserver.worldDataServer.getGeneratorSettings().shouldGenerateMapFeatures()) { // CraftBukkit
        """);
        source.replace("after ChunkStatus/q", "before ChunkStatus/i", """
            private static final IntList r = (IntList) SystemUtils.a((new IntArrayList(a().size())), (java.util.function.Consumer<IntArrayList>) (intarraylist) -> { // CraftBukkit - decompile error
        """);
        source.insert("before ChunkStatus/a(ChunkStatus)", """
            public static int getTicketLevelOffset(ChunkStatus status) { return ChunkStatus.a(status); } // Paper - OBFHELPER
        """);
        source.insert("before ChunkStatus/c()", """
            public final int getStatusIndex() { return c(); } // Paper - OBFHELPER
        """);
        source.insert("before ChunkStatus/e()", """
            public final ChunkStatus getPreviousStatus() { return this.e(); } // Paper - OBFHELPER
        """);
        source.insert("before ChunkStatus/f()", """
            public final int getNeighborRadius() { return this.f(); } // Paper - OBFHELPER
        """);
        source.insert("before ChunkStatus/a(String)", """
            // Paper start
            public static ChunkStatus getStatus(String name) {
                try {
                    // We need this otherwise we return EMPTY for invalid names
                    MinecraftKey key = new MinecraftKey(name);
                    return IRegistry.CHUNK_STATUS.getOptional(key).orElse(null);
                } catch (Exception ex) {
                    return null; // invalid name
                }
            }
            // Paper end
        """);
        source.insert("before ChunkStatus/b(ChunkStatus)", """
            public final boolean isAtLeastStatus(ChunkStatus chunkstatus) { return b(chunkstatus); } // Paper - OBFHELPER
        """);
    }
}
