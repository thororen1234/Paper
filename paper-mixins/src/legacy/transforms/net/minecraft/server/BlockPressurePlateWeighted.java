package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockPressurePlateWeighted implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after package", """

        import org.bukkit.event.entity.EntityInteractEvent; // CraftBukkit
        """);
        source.replace(
            //? if >= 1.14.4 {
            "BlockPressurePlateWeighted/b(World, BlockPosition)/i",
            //?} else if >= 1.13.2 {
            /*"head BlockPressurePlateWeighted/b(World, BlockPosition)", "after BlockPressurePlateWeighted/b(World, BlockPosition)/i",
            *///?} else {
            /*"head BlockPressurePlateWeighted/e(World, BlockPosition)", "after BlockPressurePlateWeighted/e(World, BlockPosition)/i",
            *///?}
            """
                // CraftBukkit start
                // int i = Math.min(world.a(Entity.class, BlockPressurePlateWeighted.c.a(blockposition)).size(), this.weight);
                int i = 0;
                java.util.Iterator iterator = world.a(Entity.class, BlockPressurePlateWeighted.c.a(blockposition)).iterator();

                while (iterator.hasNext()) {
                    Entity entity = (Entity) iterator.next();

                    org.bukkit.event.Cancellable cancellable;

                    if (entity instanceof EntityHuman) {
                        cancellable = org.bukkit.craftbukkit.event.CraftEventFactory.callPlayerInteractEvent((EntityHuman) entity, org.bukkit.event.block.Action.PHYSICAL, blockposition, null, null, null);
                    } else {
                        cancellable = new EntityInteractEvent(entity.getBukkitEntity(), world.getWorld().getBlockAt(blockposition.getX(), blockposition.getY(), blockposition.getZ()));
                        world.getServer().getPluginManager().callEvent((EntityInteractEvent) cancellable);
                    }

                    // We only want to block turning the plate on if all events are cancelled
                    if (!cancellable.isCancelled()) {
                        i++;
                    }
                }

                i = Math.min(i, this.weight);
                // CraftBukkit end
        """);
    }
}
