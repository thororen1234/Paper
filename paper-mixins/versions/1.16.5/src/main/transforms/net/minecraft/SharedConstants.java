package io.papermc.paper.transforms.net.minecraft;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SharedConstants implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before SharedConstants/a(String)", """
            public static String filterAllowedChatCharacters(String input) { return a(input); } // Paper - OBFHELPER
        """);
    }
}
