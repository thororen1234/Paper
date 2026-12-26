package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DoorBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before DoorBlock/neighborChanged(BlockState, Level, BlockPos, Block, Orientation, boolean)/flag", "after DoorBlock/neighborChanged(BlockState, Level, BlockPos, Block, Orientation, boolean)/call is", """
                // CraftBukkit start
                BlockPos otherHalf = pos.relative(state.getValue(DoorBlock.HALF) == DoubleBlockHalf.LOWER ? Direction.UP : Direction.DOWN);
                org.bukkit.block.Block bukkitBlock = org.bukkit.craftbukkit.block.CraftBlock.at(level, pos);
                org.bukkit.block.Block blockTop = org.bukkit.craftbukkit.block.CraftBlock.at(level, otherHalf);

                int power = bukkitBlock.getBlockPower();
                int powerTop = blockTop.getBlockPower();
                if (powerTop > power) power = powerTop;
                int oldPower = state.getValue(DoorBlock.POWERED) ? net.minecraft.world.level.redstone.Redstone.SIGNAL_MAX : net.minecraft.world.level.redstone.Redstone.SIGNAL_MIN;

                if (oldPower == 0 ^ power == 0) {
                    org.bukkit.event.block.BlockRedstoneEvent event = new org.bukkit.event.block.BlockRedstoneEvent(bukkitBlock, oldPower, power);
                    event.callEvent();

                    boolean flag = event.getNewCurrent() > 0;
                    // CraftBukkit end
        """);
    }
}
