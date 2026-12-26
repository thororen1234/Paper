package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DetectorRailBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before DetectorRailBlock/entityInside(BlockState, Level, BlockPos, Entity)/access isClientSide", """
                if (!new io.papermc.paper.event.entity.EntityInsideBlockEvent(entity.getBukkitEntity(), org.bukkit.craftbukkit.block.CraftBlock.at(level, pos)).callEvent()) { return; } // Paper - Add EntityInsideBlockEvent
        """);
        source.insert("before DetectorRailBlock/checkPressed(Level, BlockPos, BlockState)/poweredValue", """
                    if (!state.is(this)) { return; } // Paper - Fix some rails connecting improperly
        """);
        source.insert("before DetectorRailBlock/checkPressed(Level, BlockPos, BlockState)/if [3/5]", """
                    // CraftBukkit start
                    if (poweredValue != flag) {
                        org.bukkit.block.Block block = level.getWorld().getBlockAt(pos.getX(), pos.getY(), pos.getZ());

                        org.bukkit.event.block.BlockRedstoneEvent eventRedstone = new org.bukkit.event.block.BlockRedstoneEvent(block, flag ? 15 : 0, flag ? 15 : 0);
                        level.getCraftServer().getPluginManager().callEvent(eventRedstone);

                        flag = eventRedstone.getNewCurrent() > 0;
                    }
                    // CraftBukkit end
        """);
    }
}
