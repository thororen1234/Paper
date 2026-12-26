package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DefinedStructureManager implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after DefinedStructureManager/a", "after DefinedStructureManager/b", """
            private final Map<MinecraftKey, DefinedStructure> b = Maps.newConcurrentMap(); // Paper
        """);
    }
}
