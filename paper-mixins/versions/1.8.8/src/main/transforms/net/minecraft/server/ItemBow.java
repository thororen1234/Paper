package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ItemBow implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after package", """

        import org.bukkit.event.entity.EntityCombustEvent; // CraftBukkit
        """);
        source.replace("ItemBow/a(ItemStack, World, EntityHuman, int)/call setOnFire", """
                        // CraftBukkit start - call EntityCombustEvent
                        EntityCombustEvent event = new EntityCombustEvent(entityarrow.getBukkitEntity(), 100);
                        entityarrow.world.getServer().getPluginManager().callEvent(event);

                        if (!event.isCancelled()) {
                            entityarrow.setOnFire(event.getDuration());
                        }
                        // CraftBukkit end
        """);
        source.insert("after ItemBow/a(ItemStack, World, EntityHuman, int)/if [7/9]", """

                    // CraftBukkit start
                    org.bukkit.event.entity.EntityShootBowEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callEntityShootBowEvent(entityhuman, itemstack, entityarrow, f);
                    if (event.isCancelled()) {
                        event.getProjectile().remove();
                        return;
                    }

                    if (event.getProjectile() == entityarrow.getBukkitEntity()) {
                        world.addEntity(entityarrow);
                    }
                    // CraftBukkit end
        """);
        source.replace("ItemBow/a(ItemStack, World, EntityHuman, int)/call addEntity", """
                        // world.addEntity(entityarrow); // CraftBukkit - moved up
        """);
    }
}
