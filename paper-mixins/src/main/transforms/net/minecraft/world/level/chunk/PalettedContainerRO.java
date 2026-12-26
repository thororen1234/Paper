package io.papermc.paper.transforms.net.minecraft.world.level.chunk;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PalettedContainerRO implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before PalettedContainerRO/write(FriendlyByteBuf)", """
            // Paper start - Anti-Xray - Add chunk packet info
            @Deprecated @io.papermc.paper.annotation.DoNotUse
        """);
        source.insert("after PalettedContainerRO/write(FriendlyByteBuf)", """
            void write(FriendlyByteBuf buffer, io.papermc.paper.antixray.@org.jspecify.annotations.Nullable ChunkPacketInfo<T> chunkPacketInfo, int chunkSectionIndex);
            // Paper end
        """);
    }
}
