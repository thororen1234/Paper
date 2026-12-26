package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ItemBow implements SourceMixin {

    @Override
    public void apply(final Source source) {
        //? if >= 1.11.2 {
        source.insert("after package", """

        import org.bukkit.event.entity.EntityCombustEvent; // CraftBukkit
        """);
        //?} else {
        /*source.insert("after use javax", """
        import org.bukkit.event.entity.EntityCombustEvent; // CraftBukkit
        """);
        *///?}
        source.replace("ItemBow/a(ItemStack, World, EntityLiving, int)/call setOnFire", """
                                // CraftBukkit start - call EntityCombustEvent
                                EntityCombustEvent event = new EntityCombustEvent(entityarrow.getBukkitEntity(), 100);
                                entityarrow.world.getServer().getPluginManager().callEvent(event);

                                if (!event.isCancelled()) {
                                    entityarrow.setOnFire(event.getDuration());
                                }
                                // CraftBukkit end
                                }
                                // CraftBukkit start
                                org.bukkit.event.entity.EntityShootBowEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callEntityShootBowEvent(entityhuman, itemstack, entityarrow, f);
                                if (event.isCancelled()) {
                                    event.getProjectile().remove();
                                    return;
        """);
        source.replace("ItemBow/a(ItemStack, World, EntityLiving, int)/call addEntity", """
                                if (event.getProjectile() == entityarrow.getBukkitEntity()) {
                                    if (!world.addEntity(entityarrow)) {
                                        if (entityhuman instanceof EntityPlayer) {
                                            ((EntityPlayer) entityhuman).getBukkitEntity().updateInventory();
                                        }
                                        return;
                                    }
                                }
                                // CraftBukkit end
        """);
    }
}
