package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockStateBoolean implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace(
            //? if >= 1.14.4 {
            "before BlockStateBoolean/equals(Object)", "after BlockStateBoolean/equals(Object)/object",
            //?} else {
            /*"before BlockStateBoolean/equals(Object)", "head BlockStateBoolean/equals(Object)",
            *///?}
            """
            public boolean equals_unused(Object object) { // Paper
        """);
    }
}
