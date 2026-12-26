package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BellBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before BellBlock/attemptToRing(Entity, Level, BlockPos, Direction)/type_cast", """
                    // CraftBukkit start
                    if (!org.bukkit.craftbukkit.event.CraftEventFactory.handleBellRingEvent(level, pos, direction, entity)) {
                        return false;
                    }
                    // CraftBukkit end
        """);
    }
}
