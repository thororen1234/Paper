package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ItemBow implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after ItemBow/a(ItemStack, World, EntityLiving, int)/if [9/12]", """
                                // CraftBukkit start
                                org.bukkit.event.entity.EntityShootBowEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callEntityShootBowEvent(entityhuman, itemstack, itemstack1, entityarrow, entityhuman.getRaisedHand(), f, !flag1);
                                if (event.isCancelled()) {
                                    event.getProjectile().remove();
                                    return;
                                }
                                flag1 = !event.shouldConsumeItem();
                                // CraftBukkit end
        """);
        source.replace("ItemBow/a(ItemStack, World, EntityLiving, int)/call addEntity", """
                                // CraftBukkit start
                                if (event.getProjectile() == entityarrow.getBukkitEntity()) {
                                    if (!world.addEntity(entityarrow)) {
                                        if (entityhuman instanceof net.minecraft.server.level.EntityPlayer) {
                                            ((net.minecraft.server.level.EntityPlayer) entityhuman).getBukkitEntity().updateInventory();
                                        }
                                        return;
                                    }
                                }
                                // CraftBukkit end
        """);
    }
}
