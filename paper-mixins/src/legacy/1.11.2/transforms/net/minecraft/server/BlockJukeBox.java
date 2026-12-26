package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockJukeBox implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("head BlockJukeBox/TileEntityRecordPlayer/setRecord(ItemStack)", """
                    // CraftBukkit start - There can only be one
                    if (!itemstack.isEmpty()) {
                        itemstack.setCount(1);
                    }
                    // CraftBukkit end
        """);
    }
}
