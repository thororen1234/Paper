package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PacketPlayOutMapChunkBulk implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after PacketPlayOutMapChunkBulk/d", """
            private World world; // Spigot
        """);
        source.replace("after PacketPlayOutMapChunkBulk/<init>(List<Chunk>)/chunk", "after PacketPlayOutMapChunkBulk/<init>(List<Chunk>)/call a", """
                    PacketPlayOutMapChunk.ChunkMap packetplayoutmapchunk_chunkmap = chunk.getChunkMap(true, '\\uffff'); // PaperSpigot
        """);
        source.replace("after PacketPlayOutMapChunkBulk/<init>(List<Chunk>)/for_loop", "tail PacketPlayOutMapChunkBulk/<init>(List<Chunk>)", """
        \s\s\s\s\s\s\s\s
                world = ((Chunk) list.get(0)).getWorld(); // Spigot
        """);
        source.insert("before PacketPlayOutMapChunkBulk/b(PacketDataSerializer)/call writeBytes", """
                    world.spigotConfig.antiXrayInstance.obfuscate(this.a[i], this.b[i], this.c[i].b, this.c[i].a, world); // Spigot
        """);
        source.replace("after PacketPlayOutMapChunkBulk/a(PacketListenerPlayOut)", "tail PacketPlayOutMapChunkBulk", "");
    }
}
