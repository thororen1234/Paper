package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockBell implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after package", """

        import io.papermc.paper.event.block.BellRingEvent;
        """);
        source.insert("after access EnumDirection", """
        import net.minecraft.server.MCUtil;
        """);
        source.replace("BlockBell/a(World, IBlockData, MovingObjectPositionBlock, EntityHuman, boolean)/flag2", """
                    boolean flag2 = this.handleBellRing(world, blockposition, enumdirection, entityhuman); // Paper
        """);
        source.insert("head BlockBell/a(World, BlockPosition, EnumDirection)", """
                // Paper start - add ringer param
                return this.handleBellRing(world, blockposition, enumdirection, null);
            }
            public boolean handleBellRing(World world, BlockPosition blockposition, @Nullable EnumDirection enumdirection, @Nullable Entity ringer) {
                // Paper end
        """);
        source.insert("before BlockBell/a(World, BlockPosition, EnumDirection)/call a", """
                    if (!new BellRingEvent(world.getWorld().getBlockAt(MCUtil.toLocation(world, blockposition)), ringer == null ? null : ringer.getBukkitEntity()).callEvent()) return false; // Paper - BellRingEvent
        """);
    }
}
