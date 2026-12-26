package io.papermc.paper.transforms.net.minecraft.commands.arguments.blocks;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockStateParser implements SourceMixin {

    @Override
    public void apply(final Source source) {
        if (source.version().equals("26.3")) {
            source.replace("BlockStateParser/properties", """
                private final Map<Property<?>, Comparable<?>> properties = Maps.newLinkedHashMap(); // CraftBukkit - stable
            """);
        } else {
            source.replace("BlockStateParser/properties", """
                private final Map<Property<?>, Comparable<?>> properties = new java.util.LinkedHashMap<>(); // CraftBukkit - stable
            """);
        }
    }
}
