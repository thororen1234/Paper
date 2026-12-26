package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockPoweredRail implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access IBlockState", """

        import org.bukkit.craftbukkit.event.CraftEventFactory; // CraftBukkit
        """);
        source.insert("before BlockPoweredRail/a(IBlockData, World, BlockPosition, Block)/call set", """
                    // CraftBukkit start
                    int power = flag ? 15 : 0;
                    int newPower = CraftEventFactory.callRedstoneChange(world, blockposition, power, 15 - power).getNewCurrent();
                    if (newPower == power) {
                        return;
                    }
                    // CraftBukkit end
        """);
    }
}
