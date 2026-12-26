package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class RedstoneTorchBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("RedstoneTorchBlock/use Map", """
            // Paper - Faster redstone torch rapid clock removal; Move the mapped list to World
        """);
        source.replace("before RedstoneTorchBlock/tick(BlockState, ServerLevel, BlockPos, RandomSource)/list", "after RedstoneTorchBlock/tick(BlockState, ServerLevel, BlockPos, RandomSource)/call remove", """
                // Paper start - Faster redstone torch rapid clock removal
                java.util.ArrayDeque<RedstoneTorchBlock.Toggle> redstoneUpdateInfos = level.redstoneUpdateInfos;
                if (redstoneUpdateInfos != null) {
                    RedstoneTorchBlock.Toggle curr;
                    while ((curr = redstoneUpdateInfos.peek()) != null && level.getGameTime() - curr.when > 60L) {
                        redstoneUpdateInfos.poll();
                    }
        """);
        source.insert("after RedstoneTorchBlock/tick(BlockState, ServerLevel, BlockPos, RandomSource)/while_loop", """
                // Paper end - Faster redstone torch rapid clock removal
        """);
        source.insert("before RedstoneTorchBlock/tick(BlockState, ServerLevel, BlockPos, RandomSource)/call getValue", """
                // CraftBukkit start
                org.bukkit.plugin.PluginManager manager = level.getCraftServer().getPluginManager();
                org.bukkit.block.Block block = level.getWorld().getBlockAt(pos.getX(), pos.getY(), pos.getZ());
                int oldCurrent = ((Boolean) state.getValue(RedstoneTorchBlock.LIT)).booleanValue() ? 15 : 0;

                org.bukkit.event.block.BlockRedstoneEvent event = new org.bukkit.event.block.BlockRedstoneEvent(block, oldCurrent, oldCurrent);
                // CraftBukkit end
        """);
        source.insert("head RedstoneTorchBlock/tick(BlockState, ServerLevel, BlockPos, RandomSource)/block [4/6]", """
                        // CraftBukkit start
                        if (oldCurrent != 0) {
                            event.setNewCurrent(0);
                            manager.callEvent(event);
                            if (event.getNewCurrent() != 0) {
                                return;
                            }
                        }
                        // CraftBukkit end
        """);
        source.insert("head RedstoneTorchBlock/tick(BlockState, ServerLevel, BlockPos, RandomSource)/block [6/6]", """
                    // CraftBukkit start
                    if (oldCurrent != 15) {
                        event.setNewCurrent(15);
                        manager.callEvent(event);
                        if (event.getNewCurrent() != 15) {
                            return;
                        }
                    }
                    // CraftBukkit end
        """);
        source.replace("head RedstoneTorchBlock/isToggledTooFrequently(Level, BlockPos, boolean)", "after RedstoneTorchBlock/isToggledTooFrequently(Level, BlockPos, boolean)/list", """
                // Paper start - Faster redstone torch rapid clock removal
                java.util.ArrayDeque<RedstoneTorchBlock.Toggle> list = level.redstoneUpdateInfos;
                if (list == null) {
                    list = level.redstoneUpdateInfos = new java.util.ArrayDeque<>();
                }
                // Paper end - Faster redstone torch rapid clock removal
        """);
    }
}
