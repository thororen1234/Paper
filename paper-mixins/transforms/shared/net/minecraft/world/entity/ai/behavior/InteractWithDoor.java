package io.papermc.paper.transforms.net.minecraft.world.entity.ai.behavior;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class InteractWithDoor implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before InteractWithDoor/create()/call setOpen [1/2]", """
                                            // CraftBukkit start - entities opening doors
                                            org.bukkit.event.entity.EntityInteractEvent event = new org.bukkit.event.entity.EntityInteractEvent(body.getBukkitEntity(), org.bukkit.craftbukkit.block.CraftBlock.at(body.level(), fromPos));
                                            if (!event.callEvent()) {
                                                return false;
                                            }
                                            // CraftBukkit end - entities opening doors
        """);
        source.insert("before InteractWithDoor/create()/call setOpen [2/2]", """
                                            // CraftBukkit start - entities opening doors
                                            org.bukkit.event.entity.EntityInteractEvent event = new org.bukkit.event.entity.EntityInteractEvent(body.getBukkitEntity(), org.bukkit.craftbukkit.block.CraftBlock.at(body.level(), toPos));
                                            if (!event.callEvent()) {
                                                return false;
                                            }
                                            // CraftBukkit end - entities opening doors
        """);
    }
}
