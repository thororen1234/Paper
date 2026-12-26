package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PathfinderGoalDoorInteract implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before PathfinderGoalDoorInteract/a(boolean)/type_cast", """
                        // CraftBukkit start - entities opening doors
                        org.bukkit.event.entity.EntityInteractEvent event = new org.bukkit.event.entity.EntityInteractEvent(this.a.getBukkitEntity(), org.bukkit.craftbukkit.block.CraftBlock.at(this.a.world, this.b));
                        this.a.world.getServer().getPluginManager().callEvent(event);
                        if (event.isCancelled()) {
                            return;
                        }
                        // CaftBukkit end

        """);
    }
}
