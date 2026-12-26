package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockJukeBox implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after BlockJukeBox/a(GeneratorAccess, BlockPosition, IBlockData, ItemStack)/instance_of", "before BlockJukeBox/a(GeneratorAccess, BlockPosition, IBlockData, ItemStack)/call set", """
                    // CraftBukkit start - There can only be one
                    itemstack = itemstack.cloneItemStack();
                    if (!itemstack.isEmpty()) {
                        itemstack.setCount(1);
                    }
                    ((TileEntityJukeBox) tileentity).setRecord(itemstack);
                    // CraftBukkit end
        """);
    }
}
