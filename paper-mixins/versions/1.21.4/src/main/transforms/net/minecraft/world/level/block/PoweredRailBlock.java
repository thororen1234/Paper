package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PoweredRailBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before PoweredRailBlock/updateState(BlockState, Level, BlockPos, Block)/use Boolean", """
                    // CraftBukkit start
                    int power = flag ? 15 : 0;
                    int newPower = org.bukkit.craftbukkit.event.CraftEventFactory.callRedstoneChange(level, pos, power, 15 - power).getNewCurrent();
                    if (newPower == power) {
                        return;
                    }
                    // CraftBukkit end
        """);
    }
}
