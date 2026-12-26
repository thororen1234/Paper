package io.papermc.paper.transforms.net.minecraft.network.protocol.game;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ClientboundSectionBlocksUpdatePacket implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before ClientboundSectionBlocksUpdatePacket/write(FriendlyByteBuf)", """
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
