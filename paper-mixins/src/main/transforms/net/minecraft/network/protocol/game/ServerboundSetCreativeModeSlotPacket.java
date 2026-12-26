package io.papermc.paper.transforms.net.minecraft.network.protocol.game;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ServerboundSetCreativeModeSlotPacket implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("ServerboundSetCreativeModeSlotPacket/call validatedStreamCodec", """
                ItemStack.validatedStreamCodec(ItemStack.OPTIONAL_UNTRUSTED_STREAM_CODEC).apply(ByteBufCodecs::trackDepth), // Paper - Track codec depth
        """);
    }
}
