package io.papermc.paper.transforms.net.minecraft.world.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EnumItemSlot implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before EnumItemSlot/a()", """
            public EnumItemSlot.Function getType() { return this.a(); } // Paper - OBFHELPER
        """);
    }
}
