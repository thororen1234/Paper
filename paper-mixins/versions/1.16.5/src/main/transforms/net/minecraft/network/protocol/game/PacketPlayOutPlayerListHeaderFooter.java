package io.papermc.paper.transforms.net.minecraft.network.protocol.game;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PacketPlayOutPlayerListHeaderFooter implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after PacketPlayOutPlayerListHeaderFooter/footer", """
            // Paper start
            public net.kyori.adventure.text.Component adventure$header;
            public net.kyori.adventure.text.Component adventure$footer;
            // Paper end
        """);
        source.insert("head PacketPlayOutPlayerListHeaderFooter/b(PacketDataSerializer)/block", """
                // Paper start
                if (this.adventure$header != null && this.adventure$footer != null) {
                    packetdataserializer.writeComponent(this.adventure$header);
                    packetdataserializer.writeComponent(this.adventure$footer);
                    return;
                }
                // Paper end
        """);
    }
}
