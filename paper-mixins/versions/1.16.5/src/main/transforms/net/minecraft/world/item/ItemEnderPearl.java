package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ItemEnderPearl implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before ItemEnderPearl/a(World, EntityHuman, EnumHand)/plus", "after ItemEnderPearl/a(World, EntityHuman, EnumHand)/call setCooldown", """
                // CraftBukkit start - change order
        """);
        source.replace("ItemEnderPearl/a(World, EntityHuman, EnumHand)/call addEntity", """
                    // Paper start
                        com.destroystokyo.paper.event.player.PlayerLaunchProjectileEvent event = new com.destroystokyo.paper.event.player.PlayerLaunchProjectileEvent((org.bukkit.entity.Player) entityhuman.getBukkitEntity(), org.bukkit.craftbukkit.inventory.CraftItemStack.asCraftMirror(itemstack), (org.bukkit.entity.Projectile) entityenderpearl.getBukkitEntity());
                    if (event.callEvent() && world.addEntity(entityenderpearl)) {
                        if (event.shouldConsume() && !entityhuman.abilities.canInstantlyBuild) {
                            itemstack.subtract(1);
                        } else if (entityhuman instanceof net.minecraft.server.level.EntityPlayer) {
                            ((net.minecraft.server.level.EntityPlayer) entityhuman).getBukkitEntity().updateInventory();
                        }

                        world.playSound((EntityHuman) null, entityhuman.locX(), entityhuman.locY(), entityhuman.locZ(), SoundEffects.ENTITY_ENDER_PEARL_THROW, SoundCategory.NEUTRAL, 0.5F, 0.4F / (net.minecraft.world.entity.Entity.SHARED_RANDOM.nextFloat() * 0.4F + 0.8F));
                        entityhuman.b(StatisticList.ITEM_USED.b(this));
                        entityhuman.getCooldownTracker().setCooldown(this, 20);
                    } else {
                        // Paper end
                        if (entityhuman instanceof net.minecraft.server.level.EntityPlayer) {
                            ((net.minecraft.server.level.EntityPlayer) entityhuman).getBukkitEntity().updateInventory();
                        }
                        return new InteractionResultWrapper<ItemStack>(net.minecraft.world.EnumInteractionResult.FAIL, itemstack);
                    }
        """);
        source.replace("before ItemEnderPearl/a(World, EntityHuman, EnumHand)/access ITEM_USED", "after ItemEnderPearl/a(World, EntityHuman, EnumHand)/if [2/2]", """
                // Paper start - moved up
        //        world.playSound((EntityHuman) null, entityhuman.locX(), entityhuman.locY(), entityhuman.locZ(), SoundEffects.ENTITY_ENDER_PEARL_THROW, SoundCategory.NEUTRAL, 0.5F, 0.4F / (ItemEnderPearl.RANDOM.nextFloat() * 0.4F + 0.8F));
        //        entityhuman.getCooldownTracker().setCooldown(this, 20);
        //        // CraftBukkit end
        //
        //        entityhuman.b(StatisticList.ITEM_USED.b(this));
        //        if (!entityhuman.abilities.canInstantlyBuild) {
        //            itemstack.subtract(1);
        //        }
                // Paper end - moved up
        """);
    }
}
