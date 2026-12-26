package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PacketPlayOutPlayerListHeaderFooter implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("head PacketPlayOutPlayerListHeaderFooter", """

            public net.md_5.bungee.api.chat.BaseComponent[] header, footer; // Paper
        """);
        source.replace("head PacketPlayOutPlayerListHeaderFooter/b(PacketDataSerializer)", "tail PacketPlayOutPlayerListHeaderFooter/b(PacketDataSerializer)", """
                // Paper start
                if (this.header != null) {
                    packetdataserializer.a(net.md_5.bungee.chat.ComponentSerializer.toString(this.header));
                } else {
                    packetdataserializer.a(this.a);
                }

                if (this.footer != null) {
                    packetdataserializer.a(net.md_5.bungee.chat.ComponentSerializer.toString(this.footer));
                } else {
                    packetdataserializer.a(this.b);
                }
                // Paper end
        """);
        //? if < 1.9.4 {
        /*source.insert("before PacketPlayOutPlayerListHeaderFooter/a(PacketListener)", """
            // PaperSpigot start - fix compile error
            /^
        """);
        source.insert("tail PacketPlayOutPlayerListHeaderFooter", """
            ^/
            // PaperSpigot end
        """);
        *///?}
    }
}
