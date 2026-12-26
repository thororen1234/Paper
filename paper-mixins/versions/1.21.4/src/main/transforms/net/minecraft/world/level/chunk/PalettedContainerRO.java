package io.papermc.paper.transforms.net.minecraft.world.level.chunk;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PalettedContainerRO implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("tail PalettedContainerRO/write(FriendlyByteBuf)", "after PalettedContainerRO/write(FriendlyByteBuf)", """
            // Paper start - Anti-Xray - Add chunk packet info
            @Deprecated @io.papermc.paper.annotation.DoNotUse void write(FriendlyByteBuf buffer);
            void write(FriendlyByteBuf buffer, @javax.annotation.Nullable io.papermc.paper.antixray.ChunkPacketInfo<T> chunkPacketInfo, int chunkSectionIndex);
            // Paper end
        """);
    }
}
