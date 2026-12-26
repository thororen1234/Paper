package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class NextTickListEntry implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before NextTickListEntry/compareTo(Object)", "head NextTickListEntry/compareTo(Object)", """
            public int compareTo(NextTickListEntry object) {
        """);
    }
}
