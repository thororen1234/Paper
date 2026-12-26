package io.papermc.paper.transforms.net.minecraft.network.chat;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TextColor implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("TextColor/formatting", """
                .collect(ImmutableMap.toImmutableMap(Function.identity(), formatting -> new TextColor(formatting.getColor(), formatting.getName(), formatting))); // CraftBukkit
        """);
        source.insert("after TextColor/name", """
            // CraftBukkit start
            @Nullable
            public final ChatFormatting format;
        """);
        source.replace("before TextColor/<init>(int, String)", "after TextColor/<init>(int, String)/name", """
            private TextColor(int value, String name, ChatFormatting format) {
        """);
        source.insert("tail TextColor/<init>(int, String)", """
                this.format = format;
        """);
        source.insert("tail TextColor/<init>(int)", """
                this.format = null;
        """);
        source.insert("after TextColor/<init>(int)", """
            // CraftBukkit end
        """);
    }
}
