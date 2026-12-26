package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class IDataManager implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("tail IDataManager", """

            java.util.UUID getUUID(); // CraftBukkit
        """);
    }
}
