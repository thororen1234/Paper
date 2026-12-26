package io.papermc.paper.transforms.net.minecraft.network.protocol.game;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ClientboundTabListPacket implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after ClientboundTabListPacket/footer", """
            // Paper start
            public net.kyori.adventure.text.Component adventure$header;
            public net.kyori.adventure.text.Component adventure$footer;
            // Paper end
        """);
        source.insert("after ClientboundTabListPacket/write(FriendlyByteBuf)/buf", """
                // Paper start
                if (this.adventure$header != null && this.adventure$footer != null) {
                    buf.writeComponent(this.adventure$header);
                    buf.writeComponent(this.adventure$footer);
                    return;
                }
                // Paper end
        """);
    }
}
