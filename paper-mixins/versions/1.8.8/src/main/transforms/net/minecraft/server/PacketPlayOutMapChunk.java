package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PacketPlayOutMapChunk implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before PacketPlayOutMapChunk/<init>(Chunk, boolean, int)/call a", "tail PacketPlayOutMapChunk/<init>(Chunk, boolean, int)", """
                this.c = chunk.getChunkMap(flag, i); // PaperSpigot
                chunk.world.spigotConfig.antiXrayInstance.obfuscateSync(chunk.locX, chunk.locZ, c.b, c.a, chunk.world);
        """);
        source.replace("before PacketPlayOutMapChunk/a(PacketListener)", "before PacketPlayOutMapChunk/ChunkMap", "");
    }
}
