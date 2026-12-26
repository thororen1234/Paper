package io.papermc.paper.transforms.net.minecraft.world.level.redstone;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DefaultRedstoneWireEvaluator implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("DefaultRedstoneWireEvaluator/updatePowerStrength(Level, BlockPos, BlockState, Orientation, boolean)/not_equal_to", """
                // CraftBukkit start
                int oldPower = state.getValue(RedStoneWireBlock.POWER);
                if (oldPower != i) {
                    org.bukkit.event.block.BlockRedstoneEvent event = new org.bukkit.event.block.BlockRedstoneEvent(org.bukkit.craftbukkit.block.CraftBlock.at(level, pos), oldPower, i);
                    level.getCraftServer().getPluginManager().callEvent(event);

                    i = event.getNewCurrent();
                }
                if (oldPower != i) {
                    // CraftBukkit end
        """);
        source.replace("before DefaultRedstoneWireEvaluator/calculateTargetStrength(Level, BlockPos)", "after DefaultRedstoneWireEvaluator/calculateTargetStrength(Level, BlockPos)/pos", """
            public int calculateTargetStrength(Level level, BlockPos pos) { // Paper - Optimize redstone
        """);
    }
}
