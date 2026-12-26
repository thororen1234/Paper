package io.papermc.paper.transforms.net.minecraft.network.protocol.game;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ClientboundSectionBlocksUpdatePacket implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("ClientboundSectionBlocksUpdatePacket/<init>(SectionPos, ShortSet, LevelChunkSection)/call getBlockState", """
                    this.states[i] = (section != null) ? section.getBlockState(SectionPos.sectionRelativeX(packedPos), SectionPos.sectionRelativeY(packedPos), SectionPos.sectionRelativeZ(packedPos)) : net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(); // CraftBukkit - SPIGOT-6076, Mojang bug when empty chunk section notified
        """);
        source.insert("after ClientboundSectionBlocksUpdatePacket/<init>(SectionPos, ShortSet, LevelChunkSection)", """
            // CraftBukkit start - Add constructor
            public ClientboundSectionBlocksUpdatePacket(SectionPos sectionposition, ShortSet shortset, BlockState[] states) {
                this.sectionPos = sectionposition;
                this.positions = shortset.toShortArray();
                this.states = states;
            }
            // CraftBukkit end
            // Paper start - Multi Block Change API
            public ClientboundSectionBlocksUpdatePacket(SectionPos sectionPos, it.unimi.dsi.fastutil.shorts.Short2ObjectMap<BlockState> blockChanges) {
                this.sectionPos = sectionPos;
                this.positions = blockChanges.keySet().toShortArray();
                this.states = blockChanges.values().toArray(new BlockState[0]);
            }
            // Paper end - Multi Block Change API

        """);
    }
}
