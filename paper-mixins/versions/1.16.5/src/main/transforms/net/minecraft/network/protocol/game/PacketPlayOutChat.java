package io.papermc.paper.transforms.net.minecraft.network.protocol.game;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PacketPlayOutChat implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before package", """
        // mc-dev import
        """);
        source.insert("after access UUID", """
        import net.minecraft.SystemUtils;
        """);
        source.replace("head PacketPlayOutChat", "before PacketPlayOutChat/a", """
            private static final int MAX_LENGTH = Short.MAX_VALUE * 8 + 8; // Paper
        """);
        source.insert("after PacketPlayOutChat/a", """
            public net.kyori.adventure.text.Component adventure$message; // Paper
            public net.md_5.bungee.api.chat.BaseComponent[] components; // Spigot
        """);
        source.replace("after PacketPlayOutChat/<init>(IChatBaseComponent, ChatMessageType, UUID)/access b", "tail PacketPlayOutChat/<init>(IChatBaseComponent, ChatMessageType, UUID)", """
                this.c = uuid != null ? uuid : SystemUtils.getNullUUID(); // Paper
        """);
        source.replace("head PacketPlayOutChat/b(PacketDataSerializer)/block", "before PacketPlayOutChat/b(PacketDataSerializer)/call writeByte", """
                // Paper start
                if (this.adventure$message != null) {
                    packetdataserializer.writeComponent(this.adventure$message);
                } else
                // Paper end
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
