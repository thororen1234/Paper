package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ChunkStatus implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after ChunkStatus/q", "before ChunkStatus/i", """
            private static final IntList r = (IntList) SystemUtils.a((new IntArrayList(a().size())), (java.util.function.Consumer<IntArrayList>)(IntArrayList intarraylist) -> { // Paper - decompile fix
        """);
        source.insert("before ChunkStatus/a(ChunkStatus)", """
            public static int getTicketLevelOffset(ChunkStatus status) { return ChunkStatus.a(status); } // Paper - OBFHELPER
        """);
        //? if >= 1.15.2 {
        source.insert("before ChunkStatus/c()", """
            public int getStatusIndex() { return c(); } // Paper - OBFHELPER
        """);
        //?}
        source.insert("before ChunkStatus/e()", """
            public ChunkStatus getPreviousStatus() { return this.e(); } // Paper - OBFHELPER
        """);
        //? if >= 1.15.2 {
        source.insert("before ChunkStatus/f()", """
            public int getNeighborRadius() { return this.f(); } // Paper - OBFHELPER
        """);
        //?}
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
        //? if >= 1.15.2 {
        source.insert("before ChunkStatus/b(ChunkStatus)", """
            public boolean isAtLeastStatus(ChunkStatus chunkstatus) { return b(chunkstatus); } // Paper - OBFHELPER
        """);
        //?}
    }
}
