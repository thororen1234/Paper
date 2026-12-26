package io.papermc.paper.transforms.net.minecraft.network.protocol.game;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PacketPlayOutTitle implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after PacketPlayOutTitle/b", """
            public net.kyori.adventure.text.Component adventure$text; // Paper
        """);
        source.insert("after PacketPlayOutTitle/a(PacketDataSerializer)", """
            // Paper start
            public net.md_5.bungee.api.chat.BaseComponent[] components;

            public PacketPlayOutTitle(EnumTitleAction action, net.md_5.bungee.api.chat.BaseComponent[] components, int fadeIn, int stay, int fadeOut) {
                this.a = action;
                this.components = components;
                this.c = fadeIn;
                this.d = stay;
                this.e = fadeOut;
            }
            // Paper end
        """);
        source.insert("after PacketPlayOutTitle/b(PacketDataSerializer)/conditional_or", """
                    // Paper start
                    if (this.adventure$text != null) {
                        packetdataserializer.writeComponent(this.adventure$text);
                    } else if (this.components != null) {
                        packetdataserializer.writeComponent(this.components);
                    } else
                    // Paper end
        """);
    }
}
