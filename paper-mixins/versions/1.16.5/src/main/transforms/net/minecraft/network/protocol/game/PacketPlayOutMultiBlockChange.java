package io.papermc.paper.transforms.net.minecraft.network.protocol.game;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PacketPlayOutMultiBlockChange implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("PacketPlayOutMultiBlockChange/<init>(SectionPosition, ShortSet, ChunkSection, boolean)/call b", """
                    this.c[i] = (chunksection != null) ? chunksection.getType(SectionPosition.a(short0), SectionPosition.b(short0), SectionPosition.c(short0)) : net.minecraft.world.level.block.Blocks.AIR.getBlockData(); // CraftBukkit - SPIGOT-6076, Mojang bug when empty chunk section notified
        """);
    }
}
