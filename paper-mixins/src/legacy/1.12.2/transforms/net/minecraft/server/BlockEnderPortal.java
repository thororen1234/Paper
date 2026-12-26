package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockEnderPortal implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert(
            //? if >= 1.13.2 {
            "after use java",
            //?} else {
            /*"after use javax",
            *///?}
            """

        import org.bukkit.event.entity.EntityPortalEnterEvent; // CraftBukkit
        """);
        source.insert(
            //? if >= 1.13.2 {
            "after BlockEnderPortal/a(IBlockData, World, BlockPosition, Entity)/call c",
            //?} else {
            /*"after BlockEnderPortal/a(World, BlockPosition, IBlockData, Entity)/call c",
            *///?}
            """
                    // CraftBukkit start - Entity in portal
                    EntityPortalEnterEvent event = new EntityPortalEnterEvent(entity.getBukkitEntity(), new org.bukkit.Location(world.getWorld(), blockposition.getX(), blockposition.getY(), blockposition.getZ()));
                    world.getServer().getPluginManager().callEvent(event);
                    // CraftBukkit end
        """);
    }
}
