package io.papermc.paper.transforms.net.minecraft.network.protocol.game;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ServerboundChatCommandSignedPacket implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("ServerboundChatCommandSignedPacket/access STRING_UTF8", """
                ByteBufCodecs.stringUtf8(net.minecraft.network.protocol.game.ServerboundChatCommandPacket.MAX_CHAT_PACKET_INPUT_SIZE), // Paper - limit chat command inputs
        """);
    }
}
