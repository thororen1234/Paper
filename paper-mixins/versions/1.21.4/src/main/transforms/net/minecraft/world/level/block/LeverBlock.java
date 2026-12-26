package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LeverBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before LeverBlock/useWithoutItem(BlockState, Level, BlockPos, Player, BlockHitResult)/use this", """
                    // CraftBukkit start - Interact Lever
                    boolean powered = state.getValue(LeverBlock.POWERED); // Old powered state
                    org.bukkit.block.Block block = level.getWorld().getBlockAt(pos.getX(), pos.getY(), pos.getZ());
                    int old = (powered) ? 15 : 0;
                    int current = (!powered) ? 15 : 0;

                    org.bukkit.event.block.BlockRedstoneEvent eventRedstone = new org.bukkit.event.block.BlockRedstoneEvent(block, old, current);
                    level.getCraftServer().getPluginManager().callEvent(eventRedstone);

                    if ((eventRedstone.getNewCurrent() > 0) != (!powered)) {
                        return InteractionResult.SUCCESS;
                    }
                    // CraftBukkit end
        """);
    }
}
