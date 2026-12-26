package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BellBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access Direction", """
        import net.minecraft.server.MCUtil;
        """);
        source.insert("before BellBlock/attemptToRing(Entity, Level, BlockPos, Direction)/call onHit", """
                    if (!new io.papermc.paper.event.block.BellRingEvent(world.getWorld().getBlockAt(MCUtil.toLocation(world, pos)), entity == null ? null : entity.getBukkitEntity()).callEvent()) return false; // Paper - BellRingEvent
        """);
    }
}
