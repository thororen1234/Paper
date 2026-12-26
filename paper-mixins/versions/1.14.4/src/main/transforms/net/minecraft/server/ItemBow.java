package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ItemBow implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after ItemBow/<init>(Item.Info)/call super", """
                // CraftBukkit start - obfuscator went a little crazy
                /*
        """);
        source.insert("tail ItemBow/<init>(Item.Info)", """
                */
                // CraftBukkit end
        """);
        source.insert("before ItemBow/a(ItemStack, World, EntityLiving, int)/access isClientSide", """
                            boolean consumeArrow = true; // Paper
        """);
        source.insert("after ItemBow/a(ItemStack, World, EntityLiving, int)/if [9/12]", """
                                // CraftBukkit start
                                org.bukkit.event.entity.EntityShootBowEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callEntityShootBowEvent(entityhuman, itemstack, itemstack1, entityarrow, f); // Paper
                                if (event.isCancelled()) {
                                    event.getProjectile().remove();
                                    return;
                                }
                                // CraftBukkit end
        """);
        source.replace("after ItemBow/a(ItemStack, World, EntityLiving, int)/call damage", "before ItemBow/a(ItemStack, World, EntityLiving, int)/access fromPlayer", """
                                consumeArrow = event.getConsumeArrow(); // Paper
                                if (!consumeArrow || flag1 || (entityhuman.abilities.canInstantlyBuild && ((itemstack1.getItem() == Items.SPECTRAL_ARROW) || (itemstack1.getItem() == Items.TIPPED_ARROW)))) { // Paper - add
        """);
        source.replace("ItemBow/a(ItemStack, World, EntityLiving, int)/call addEntity", """
                                // CraftBukkit start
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
        source.replace("after ItemBow/a(ItemStack, World, EntityLiving, int)/divide", "before ItemBow/a(ItemStack, World, EntityLiving, int)/call subtract", """
                            if (!flag1 && !entityhuman.abilities.canInstantlyBuild && consumeArrow) { // Paper
        """);
    }
}
