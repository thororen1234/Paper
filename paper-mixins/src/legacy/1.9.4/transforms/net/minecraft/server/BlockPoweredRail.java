package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockPoweredRail implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use javax", """

        import org.bukkit.craftbukkit.event.CraftEventFactory; // CraftBukkit
        """);
        source.insert("before BlockPoweredRail/b(IBlockData, World, BlockPosition, Block)/call set", """
                    // CraftBukkit start
                    int power = (Boolean)iblockdata.get(POWERED) ? 15 : 0;
                    int newPower = CraftEventFactory.callRedstoneChange(world, blockposition.getX(), blockposition.getY(), blockposition.getZ(), power, 15 - power).getNewCurrent();
                    if (newPower == power) {
                        return;
                    }
                    // CraftBukkit end
        """);
    }
}
