package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PacketPlayOutChat implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after PacketPlayOutChat/a", """
            public net.md_5.bungee.api.chat.BaseComponent[] components; // Spigot
        """);
        source.replace(
            //? if >= 1.12.2 {
            "head PacketPlayOutChat/b(PacketDataSerializer)", "before PacketPlayOutChat/b(PacketDataSerializer)/call writeByte",
            //?} else {
            /*"head PacketPlayOutChat/b(PacketDataSerializer)", "after PacketPlayOutChat/b(PacketDataSerializer)/call a",
            *///?}
            """
                // Spigot start
                if (components != null) {
                    //packetdataserializer.a(net.md_5.bungee.chat.ComponentSerializer.toString(components)); // Paper - comment, replaced with below
                    // Paper start - don't nest if we don't need to so that we can preserve formatting
                    if (this.components.length == 1) {
                        packetdataserializer.a(net.md_5.bungee.chat.ComponentSerializer.toString(this.components[0]));
                    } else {
                        packetdataserializer.a(net.md_5.bungee.chat.ComponentSerializer.toString(this.components));
                    }
                    // Paper end
                } else {
                    packetdataserializer.a(this.a);
                }
                // Spigot end
        """);
    }
}
