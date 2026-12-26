package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PathfinderGoalBreakDoor implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before PathfinderGoalBreakDoor/e()/call setAir", """
                    // CraftBukkit start
                    if (org.bukkit.craftbukkit.event.CraftEventFactory.callEntityBreakDoorEvent(this.a, this.b.getX(), this.b.getY(), this.b.getZ()).isCancelled()) {
                        this.c();
                        return;
                    }
                    // CraftBukkit end
        """);
    }
}
