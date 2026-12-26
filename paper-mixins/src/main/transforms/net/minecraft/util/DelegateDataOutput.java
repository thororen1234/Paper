package io.papermc.paper.transforms.net.minecraft.util;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DelegateDataOutput implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("DelegateDataOutput/parent", "    public final DataOutput parent; // Paper - Optimize NBT reading/writing\n");
    }
}
