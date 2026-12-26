package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockFenceGate implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after BlockFenceGate/doPhysics(IBlockData, World, BlockPosition, Block, BlockPosition, boolean)/flag1", """
                    // CraftBukkit start
                    boolean oldPowered = iblockdata.get(BlockFenceGate.POWERED);
                    if (oldPowered != flag1) {
                        int newPower = flag1 ? 15 : 0;
                        int oldPower = oldPowered ? 15 : 0;
                        org.bukkit.block.Block bukkitBlock = org.bukkit.craftbukkit.block.CraftBlock.at(world, blockposition);
                        org.bukkit.event.block.BlockRedstoneEvent eventRedstone = new org.bukkit.event.block.BlockRedstoneEvent(bukkitBlock, oldPower, newPower);
                        world.getServer().getPluginManager().callEvent(eventRedstone);
                        flag1 = eventRedstone.getNewCurrent() > 0;
                    }
                    // CraftBukkit end
        """);
    }
}
