package io.papermc.paper.transforms.net.minecraft.network.protocol.game;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PacketPlayInSettings implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before PacketPlayInSettings/d()", """
            public EnumChatVisibility getChatVisibility() { return d(); } // Paper - OBFHELPER
        """);
        source.insert("before PacketPlayInSettings/e()", """
            public boolean hasChatColorsEnabled() { return e(); } // Paper - OBFHELPER
        """);
        source.insert("before PacketPlayInSettings/f()", """
            public int getSkinParts() { return f(); } // Paper - OBFHELPER
        """);
    }
}
