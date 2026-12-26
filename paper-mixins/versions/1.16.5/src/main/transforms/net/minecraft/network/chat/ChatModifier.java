package io.papermc.paper.transforms.net.minecraft.network.chat;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ChatModifier implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after ChatModifier/setItalic(Boolean)", """

            // CraftBukkit start
            public ChatModifier setStrikethrough(@Nullable Boolean obool) {
                return new ChatModifier(this.color, this.bold, this.italic, this.underlined, obool, this.obfuscated, this.clickEvent, this.hoverEvent, this.insertion, this.font);
            }

            public ChatModifier setUnderline(@Nullable Boolean obool) {
                return new ChatModifier(this.color, this.bold, this.italic, obool, this.strikethrough, this.obfuscated, this.clickEvent, this.hoverEvent, this.insertion, this.font);
            }

            public ChatModifier setRandom(@Nullable Boolean obool) {
                return new ChatModifier(this.color, this.bold, this.italic, this.underlined, this.strikethrough, obool, this.clickEvent, this.hoverEvent, this.insertion, this.font);
            }
            // CraftBukkit end
        """);
    }
}
