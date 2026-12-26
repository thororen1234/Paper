package io.papermc.paper.transforms.net.minecraft.world.level.redstone;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ExperimentalRedstoneWireEvaluator implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("ExperimentalRedstoneWireEvaluator/updatePowerStrength(Level, BlockPos, BlockState, Orientation, boolean)/call is", """
                    // CraftBukkit start
                    int oldPower = blockState.getValue(RedStoneWireBlock.POWER); // Paper - Call BlockRedstoneEvent properly; get the previous power from the right state
                    if (oldPower != i) {
                        org.bukkit.event.block.BlockRedstoneEvent event = new org.bukkit.event.block.BlockRedstoneEvent(org.bukkit.craftbukkit.block.CraftBlock.at(level, blockPos), oldPower, i);
                        level.getCraftServer().getPluginManager().callEvent(event);

                        i = event.getNewCurrent();
                    }
                    if (blockState.is(this.wireBlock) && oldPower != i) {
                        // CraftBukkit end
        """);
    }
}
