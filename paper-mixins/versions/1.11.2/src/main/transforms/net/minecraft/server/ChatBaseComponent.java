package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ChatBaseComponent implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head ChatBaseComponent/hashCode()", "tail ChatBaseComponent/hashCode()", """
                return 31 * this.getChatModifier().hashCode() + this.a.hashCode(); // CraftBukkit - fix null pointer
        """);
    }
}
