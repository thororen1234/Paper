package io.papermc.paper.transforms.net.minecraft.network.protocol.game;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ServerboundChatCommandPacket implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before ServerboundChatCommandPacket/call codec", """
            public static final Integer MAX_CHAT_PACKET_INPUT_SIZE = Integer.getInteger("paper.maxChatCommandInputSize", 256); // Paper - limit chat command inputs
        """);
        source.replace("ServerboundChatCommandPacket/<init>(FriendlyByteBuf)/call this", """
                this(input.readUtf(MAX_CHAT_PACKET_INPUT_SIZE)); // Paper - limit chat command inputs
        """);
    }
}
