package io.papermc.paper.transforms.net.minecraft.world.entity.ai.goal;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PathfinderGoalBreakDoor implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after PathfinderGoalBreakDoor/e()/conditional_and", """
                    // CraftBukkit start
                    if (org.bukkit.craftbukkit.event.CraftEventFactory.callEntityBreakDoorEvent(this.entity, this.door).isCancelled()) {
                        this.c();
                        return;
                    }
                    // CraftBukkit end
        """);
    }
}
