package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ItemCrossbow implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after ItemCrossbow/<init>(Item.Info)/call super", """
                // CraftBukkit start - obfuscator went a little crazy
                /*
        """);
        source.insert("tail ItemCrossbow/<init>(Item.Info)", """
                */
                // CraftBukkit end
        """);
        source.insert("after ItemCrossbow/a(EntityLiving, ItemStack)/if [2/3]", """
                    // CraftBukkit start - SPIGOT-4870, MC-150847
                    else if (itemstack1.isEmpty()) {
                        return false;
                    }
                    // CraftBukkit end
        """);
        source.insert(
            //? if >= 1.15.2 {
            "after ItemCrossbow/a(World, EntityLiving, EnumHand, ItemStack, ItemStack, float, boolean, float, float, float)/minus",
            //?} else {
            /*"after ItemCrossbow/a(World, EntityLiving, EnumHand, ItemStack, ItemStack, float, boolean, float, float, float)/plus",
            *///?}
            """
                        ((EntityFireworks) object).spawningEntity = entityliving.getUniqueID(); // Paper
        """);
        source.insert("after ItemCrossbow/a(World, EntityLiving, EnumHand, ItemStack, ItemStack, float, boolean, float, float, float)/if [4/4]", """
                    // CraftBukkit start
                    org.bukkit.event.entity.EntityShootBowEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callEntityShootBowEvent(entityliving, itemstack, itemstack1, (IProjectile) object, f); // Paper // TODO: consume??
                    if (event.isCancelled()) {
                        event.getProjectile().remove();
                        return;
                    }
                    // CraftBukkit end
        """);
        source.replace(
            //? if >= 1.15.2 {
            "after ItemCrossbow/a(World, EntityLiving, EnumHand, ItemStack, ItemStack, float, boolean, float, float, float)/call damage", "before ItemCrossbow/a(World, EntityLiving, EnumHand, ItemStack, ItemStack, float, boolean, float, float, float)/call locY",
            //?} else {
            /*"after ItemCrossbow/a(World, EntityLiving, EnumHand, ItemStack, ItemStack, float, boolean, float, float, float)/call damage", "before ItemCrossbow/a(World, EntityLiving, EnumHand, ItemStack, ItemStack, float, boolean, float, float, float)/null_literal",
            *///?}
            """
                    // CraftBukkit start
                    if (event.getProjectile() == ((Entity) object).getBukkitEntity()) {
                        if (!world.addEntity((Entity) object)) {
                            if (entityliving instanceof EntityPlayer) {
                                ((EntityPlayer) entityliving).getBukkitEntity().updateInventory();
                            }
                            return;
                        }
                    }
                    // CraftBukkit end
        """);
    }
}
