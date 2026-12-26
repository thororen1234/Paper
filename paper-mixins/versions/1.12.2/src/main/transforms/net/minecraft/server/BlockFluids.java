package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockFluids implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before BlockFluids/e(World, BlockPosition, IBlockData)/access OBSIDIAN", "before BlockFluids/e(World, BlockPosition, IBlockData)/return [1/3]", """
                            // CraftBukkit start
                            if (org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockFormEvent(world, blockposition, Blocks.OBSIDIAN.getBlockData(), null)) {
                                this.fizz(world, blockposition);
                            }
                            // CraftBukkit end
        """);
        source.replace("after BlockFluids/e(World, BlockPosition, IBlockData)/less_than_equal", "before BlockFluids/e(World, BlockPosition, IBlockData)/return [2/3]", """
                            // CraftBukkit start
                            if (org.bukkit.craftbukkit.event.CraftEventFactory.handleBlockFormEvent(world, blockposition, Blocks.COBBLESTONE.getBlockData(), null)) {
                                this.fizz(world, blockposition);
                            }
                            // CraftBukkit end
        """);
    }
}
