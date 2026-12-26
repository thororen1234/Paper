package io.papermc.paper.transforms.net.minecraft.world.entity.ai.behavior;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class InteractWithDoor implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("head InteractWithDoor/create()/block [7/10]", """
                                            // CraftBukkit start - entities opening doors
                                            org.bukkit.event.entity.EntityInteractEvent event = new org.bukkit.event.entity.EntityInteractEvent(entity.getBukkitEntity(), org.bukkit.craftbukkit.block.CraftBlock.at(entity.level(), blockPos));
                                            if (!event.callEvent()) {
                                                return false;
                                            }
                                            // CraftBukkit end - entities opening doors
        """);
        source.insert("head InteractWithDoor/create()/block [9/10]", """
                                            // CraftBukkit start - entities opening doors
                                            org.bukkit.event.entity.EntityInteractEvent event = new org.bukkit.event.entity.EntityInteractEvent(entity.getBukkitEntity(), org.bukkit.craftbukkit.block.CraftBlock.at(entity.level(), blockPos1));
                                            if (!event.callEvent()) {
                                                return false;
                                            }
                                            // CraftBukkit end - entities opening doors
        """);
    }
}
