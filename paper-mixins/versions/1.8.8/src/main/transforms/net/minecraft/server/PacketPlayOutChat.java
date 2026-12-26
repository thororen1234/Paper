package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PacketPlayOutChat implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after PacketPlayOutChat/a", """
            public net.md_5.bungee.api.chat.BaseComponent[] components; // Spigot
        """);
        source.replace("head PacketPlayOutChat/b(PacketDataSerializer)", "after PacketPlayOutChat/b(PacketDataSerializer)/call a", """
                // Spigot start
                if (components != null) {
                    packetdataserializer.a(net.md_5.bungee.chat.ComponentSerializer.toString(components));
                } else {
                    packetdataserializer.a(this.a);
                }
                // Spigot end
        """);
        source.replace("after PacketPlayOutChat/b()", "tail PacketPlayOutChat", "");
    }
}
