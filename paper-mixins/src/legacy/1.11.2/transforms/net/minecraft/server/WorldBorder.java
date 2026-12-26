package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class WorldBorder implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert(
            //? if >= 1.13.2 {
            "after WorldBorder/i",
            //?} else {
            /*"after WorldBorder/l",
            *///?}
            """
            public WorldServer world; // CraftBukkit
        """);
        source.replace("before WorldBorder/a(BlockPosition)", "head WorldBorder/a(BlockPosition)", """
            public boolean isInBounds(BlockPosition blockposition) { return a(blockposition); }public boolean a(BlockPosition blockposition) { // Paper - OBFHELPER
        """);
        source.insert("after WorldBorder/a(BlockPosition)", """

            // Paper start
            private final BlockPosition.MutableBlockPosition mutPos = new BlockPosition.MutableBlockPosition();
            public boolean isBlockInBounds(int chunkX, int chunkZ) {
                mutPos.setValues(chunkX, 64, chunkZ);
                return isInBounds(mutPos);
            }
            public boolean isChunkInBounds(int chunkX, int chunkZ) {
                mutPos.setValues(((chunkX << 4) + 15), 64, (chunkZ << 4) + 15);
                return isInBounds(mutPos);
            }
            // Paper end
        """);
        source.insert("head WorldBorder/a(IWorldBorderListener)", """
                if (a.contains(iworldborderlistener)) return; // CraftBukkit
        """);
    }
}
