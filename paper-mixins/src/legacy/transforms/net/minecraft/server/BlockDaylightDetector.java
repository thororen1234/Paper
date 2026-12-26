package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockDaylightDetector implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert(
            //? if >= 1.9.4 {
            "after BlockDaylightDetector/c(World, BlockPosition)/call get",
            //?} else {
            /*"after BlockDaylightDetector/f(World, BlockPosition)/call get",
            *///?}
            """
                        i = org.bukkit.craftbukkit.event.CraftEventFactory.callRedstoneChange(world, blockposition.getX(), blockposition.getY(), blockposition.getZ(), ((Integer) iblockdata.get(POWER)), i).getNewCurrent(); // CraftBukkit - Call BlockRedstoneEvent
        """);
    }
}
