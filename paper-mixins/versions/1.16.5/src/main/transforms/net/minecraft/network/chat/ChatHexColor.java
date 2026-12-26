package io.papermc.paper.transforms.net.minecraft.network.chat;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ChatHexColor implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after ChatHexColor/call of", "after ChatHexColor/call e", """
                return new ChatHexColor(enumchatformat.e(), enumchatformat.f(), enumchatformat); // CraftBukkit
        """);
        source.insert("after ChatHexColor/name", """
            // CraftBukkit start
            @Nullable
            public final EnumChatFormat format;
        """);
        source.replace("before ChatHexColor/<init>(int, String)", "head ChatHexColor/<init>(int, String)", """
            private ChatHexColor(int i, String s, EnumChatFormat format) {
        """);
        source.insert("tail ChatHexColor/<init>(int, String)", """
                this.format = format;
        """);
        source.insert("tail ChatHexColor/<init>(int)", """
                this.format = null;
        """);
        source.insert("after ChatHexColor/<init>(int)", """
            // CraftBukkit end
        """);
    }
}
