package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class NavigationAbstract implements SourceMixin {

    @Override
    public void apply(final Source source) {
        //? if >= 1.11.2 {
        source.replace("NavigationAbstract/a", """
            protected EntityInsentient a; public Entity getEntity() { return a; } // Paper - OBFHELPER
        """);
        source.insert("after NavigationAbstract/a(BlockPosition)/modifiers", """
                if (!getEntity().getWorld().getWorldBorder().isInBounds(blockposition)) return null; // Paper - don't path out of world border
        """);
        //?} else if >= 1.10.2 {
        /*source.replace("NavigationAbstract/a", """
            protected EntityInsentient a; public Entity getEntity() { return a; } // Paper - OBFHELPER
        """);
        *///?} else {
        /*source.replace("after NavigationAbstract/f", "after NavigationAbstract/a", """
            protected EntityInsentient a;public Entity getEntity() { return a; } // Paper
        """);
        *///?}
        source.insert("before NavigationAbstract/a(BlockPosition)/assignment", """
                    if (!new com.destroystokyo.paper.event.entity.EntityPathfindEvent(getEntity().getBukkitEntity(), MCUtil.toLocation(getEntity().world, blockposition), null).callEvent()) { return null; } // Paper
        """);
        //? if >= 1.11.2 {
        source.insert("after NavigationAbstract/a(Entity)/blockposition", """
                    if (!getEntity().getWorld().getWorldBorder().isInBounds(blockposition)) return null; // Paper - don't path out of world border
        """);
        //?}
        source.insert("before NavigationAbstract/a(Entity)/assignment", """
                        if (!new com.destroystokyo.paper.event.entity.EntityPathfindEvent(getEntity().getBukkitEntity(), MCUtil.toLocation(entity.world, blockposition), entity.getBukkitEntity()).callEvent()) { return null; } // Paper
        """);
        source.insert("head NavigationAbstract/a(Entity, double)", """
                // Paper start - Pathfinding optimizations
                if (this.pathfindFailures > 10 && this.c == null && MinecraftServer.currentTick < this.lastFailure + 40) {
                    return false;
                }

        """);
        source.replace("before NavigationAbstract/a(Entity, double)/return", "tail NavigationAbstract/a(Entity, double)", """
                if (pathentity != null && this.a(pathentity, d0)) {
                    this.lastFailure = 0;
                    this.pathfindFailures = 0;
                    return true;
                } else {
                    this.pathfindFailures++;
                    this.lastFailure = MinecraftServer.currentTick;
                    return false;
                }
        """);
        source.insert("after NavigationAbstract/a(Entity, double)", """
            private int lastFailure = 0;
            private int pathfindFailures = 0;
            // Paper end
        """);
        source.insert("head NavigationAbstract/o()", """
                this.pathfindFailures = 0; this.lastFailure = 0; // Paper - Pathfinding optimizations
        """);
    }
}
