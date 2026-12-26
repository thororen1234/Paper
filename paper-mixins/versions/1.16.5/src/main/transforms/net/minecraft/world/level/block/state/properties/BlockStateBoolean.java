package io.papermc.paper.transforms.net.minecraft.world.level.block.state.properties;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockStateBoolean implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before BlockStateBoolean/equals(Object)", "after BlockStateBoolean/equals(Object)/object", """
            public boolean equals_unused(Object object) { // Paper
        """);
    }
}
