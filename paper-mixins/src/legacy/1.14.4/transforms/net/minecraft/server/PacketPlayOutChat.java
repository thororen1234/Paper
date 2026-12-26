package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PacketPlayOutChat implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head PacketPlayOutChat", "before PacketPlayOutChat/a", """
            private static final int MAX_LENGTH = Short.MAX_VALUE * 8 + 8; // Paper
        """);
        source.insert("after PacketPlayOutChat/a", """
            public net.md_5.bungee.api.chat.BaseComponent[] components; // Spigot
        """);
        source.replace(
            //? if >= 1.14.4 {
            "head PacketPlayOutChat/b(PacketDataSerializer)/block", "before PacketPlayOutChat/b(PacketDataSerializer)/call writeByte",
            //?} else {
            /*"head PacketPlayOutChat/b(PacketDataSerializer)", "before PacketPlayOutChat/b(PacketDataSerializer)/call writeByte",
            *///?}
            """
                // Spigot start
                if (components != null) {
                    //packetdataserializer.a(net.md_5.bungee.chat.ComponentSerializer.toString(components)); // Paper - comment, replaced with below
                    // Paper start - don't nest if we don't need to so that we can preserve formatting
                    if (this.components.length == 1) {
                        packetdataserializer.a(net.md_5.bungee.chat.ComponentSerializer.toString(this.components[0]), MAX_LENGTH); // Paper - use proper max length
                    } else {
                        packetdataserializer.a(net.md_5.bungee.chat.ComponentSerializer.toString(this.components), MAX_LENGTH); // Paper - use proper max length
                    }
                    // Paper end
                } else {
                    packetdataserializer.a(this.a);
                }
                // Spigot end
        """);
    }
}
