package io.papermc.paper.transforms.net.minecraft.world.level.block.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TileEntityBell implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access Particles", """
        import net.minecraft.server.MCUtil;
        """);
        source.replace("after TileEntityBell/c", "after TileEntityBell/i", """
            private List<EntityLiving> h; private List<EntityLiving> getEntitiesAtRing() { return this.h; } // Paper - OBFHELPER
            private boolean i; private boolean getShouldReveal() { return this.i; } // Paper - OBFHELPER
        """);
        source.insert("after TileEntityBell/tick()/assignment [1/4]", """
                    // Paper start
                    if (!this.getShouldReveal()) {
                        this.getEntitiesAtRing().clear();
                    }
                    // Paper end
        """);
        source.insert("after TileEntityBell/tick()/call b", """
                        this.getEntitiesAtRing().clear(); // Paper
        """);
        source.replace("after TileEntityBell/f()/call isAlive", "after TileEntityBell/f()/call setMemory", """
                            entityliving.getBehaviorController().setMemory(MemoryModuleType.HEARD_BELL_TIME, this.world.getTime()); // Paper - decompile fix
        """);
        source.insert("tail TileEntityBell/f()", """
                this.getEntitiesAtRing().removeIf(e -> !e.isAlive()); // Paper
        """);
        source.insert("head TileEntityBell/b(EntityLiving)", """
                if (!new io.papermc.paper.event.block.BellRevealRaiderEvent(world.getWorld().getBlockAt(MCUtil.toLocation(world, position)), entityliving.getBukkitEntity()).callEvent()) return; // Paper - BellRevealRaiderEvent
        """);
    }
}
