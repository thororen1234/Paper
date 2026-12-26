package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class IChatBaseComponent implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before IChatBaseComponent/ChatSerializer/a(String)", """
                @Nullable public static IChatBaseComponent jsonToComponent(String json) { return a(json);} // Paper - OBFHELPER
        """);
    }
}
