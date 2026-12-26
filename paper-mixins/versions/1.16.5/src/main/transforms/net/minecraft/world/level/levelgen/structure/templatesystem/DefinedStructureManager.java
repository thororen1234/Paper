package io.papermc.paper.transforms.net.minecraft.world.level.levelgen.structure.templatesystem;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DefinedStructureManager implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("DefinedStructureManager/b", """
            private final Map<MinecraftKey, DefinedStructure> b = Maps.newConcurrentMap(); // SPIGOT-5287
        """);
    }
}
