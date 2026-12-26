package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PacketPlayOutTitle implements SourceMixin {

    @Override
    public void apply(final Source source) {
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
        source.replace("after PacketPlayOutTitle/b(PacketDataSerializer)/conditional_or", "after PacketPlayOutTitle/b(PacketDataSerializer)/access b", """
                    // Paper start
                    if (this.components != null) {
                        packetdataserializer.a(net.md_5.bungee.chat.ComponentSerializer.toString(components));
                    } else {
                        packetdataserializer.a(this.b);
                    }
                    // Paper end
        """);
    }
}
