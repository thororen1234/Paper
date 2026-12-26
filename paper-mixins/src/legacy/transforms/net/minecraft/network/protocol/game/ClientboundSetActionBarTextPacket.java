package io.papermc.paper.transforms.net.minecraft.network.protocol.game;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ClientboundSetActionBarTextPacket implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after ClientboundSetActionBarTextPacket/text", """
            public net.kyori.adventure.text.Component adventure$text; // Paper
            public net.md_5.bungee.api.chat.BaseComponent[] components; // Paper
        """);
        source.insert("after ClientboundSetActionBarTextPacket/write(FriendlyByteBuf)/buf", """
                // Paper start
                if (this.adventure$text != null) {
                    buf.writeComponent(this.adventure$text);
                } else if (this.components != null) {
                    buf.writeComponent(this.components);
                } else
                // Paper end
        """);
    }
}
