package io.papermc.paper.transforms.net.minecraft.network.protocol.game;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ServerboundSetGameRulePacket implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("ServerboundSetGameRulePacket/call list", """
                ServerboundSetGameRulePacket.Entry.STREAM_CODEC.apply(ByteBufCodecs.list(128)), ServerboundSetGameRulePacket::entries, ServerboundSetGameRulePacket::new // Paper - add limit
        """);
    }
}
