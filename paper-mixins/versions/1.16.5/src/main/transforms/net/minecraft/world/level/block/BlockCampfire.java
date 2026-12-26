package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockCampfire implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before BlockCampfire/a(IBlockData, World, BlockPosition, Entity)/if", """
                if (!new io.papermc.paper.event.entity.EntityInsideBlockEvent(entity.getBukkitEntity(), org.bukkit.craftbukkit.block.CraftBlock.at(world, blockposition)).callEvent()) { return; } // Paper
        """);
        source.replace("BlockCampfire/remove(IBlockData, World, BlockPosition, IBlockData, boolean)/tileentity", """
                    TileEntity tileentity = world.getTileEntity(blockposition, !iblockdata1.isSameInstance(Blocks.WATER)); // Don't validate TE when removing campfire in water
        """);
        source.insert("before BlockCampfire/a(World, IBlockData, MovingObjectPositionBlock, IProjectile)/call set", """
                        // CraftBukkit start
                        if (org.bukkit.craftbukkit.event.CraftEventFactory.callBlockIgniteEvent(world, blockposition, iprojectile).isCancelled()) {
                            return;
                        }
                        // CraftBukkit end
        """);
    }
}
