package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ItemEgg implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("ItemEgg/a(World, EntityHuman, EnumHand)/plus", """
                // world.playSound((EntityHuman) null, entityhuman.locX(), entityhuman.locY(), entityhuman.locZ(), SoundEffects.ENTITY_EGG_THROW, SoundCategory.PLAYERS, 0.5F, 0.4F / (ItemEgg.RANDOM.nextFloat() * 0.4F + 0.8F)); // CraftBukkit - moved down
        """);
        source.replace("ItemEgg/a(World, EntityHuman, EnumHand)/call addEntity", """
                    // Paper start
                    com.destroystokyo.paper.event.player.PlayerLaunchProjectileEvent event = new com.destroystokyo.paper.event.player.PlayerLaunchProjectileEvent((org.bukkit.entity.Player) entityhuman.getBukkitEntity(), org.bukkit.craftbukkit.inventory.CraftItemStack.asCraftMirror(itemstack), (org.bukkit.entity.Projectile) entityegg.getBukkitEntity());
                    if (event.callEvent() && world.addEntity(entityegg)) {
                        if (event.shouldConsume() && !entityhuman.abilities.canInstantlyBuild) {
                            itemstack.subtract(1);
                        } else if (entityhuman instanceof net.minecraft.server.level.EntityPlayer) {
                            ((net.minecraft.server.level.EntityPlayer) entityhuman).getBukkitEntity().updateInventory();
                        }

                        world.playSound((EntityHuman) null, entityhuman.locX(), entityhuman.locY(), entityhuman.locZ(), SoundEffects.ENTITY_EGG_THROW, SoundCategory.PLAYERS, 0.5F, 0.4F / (net.minecraft.world.entity.Entity.SHARED_RANDOM.nextFloat() * 0.4F + 0.8F));
                        entityhuman.b(StatisticList.ITEM_USED.b(this));
                    } else {
                        if (entityhuman instanceof net.minecraft.server.level.EntityPlayer) {
                            ((net.minecraft.server.level.EntityPlayer) entityhuman).getBukkitEntity().updateInventory();
                        }
                        return new InteractionResultWrapper<ItemStack>(net.minecraft.world.EnumInteractionResult.FAIL, itemstack);
                    }
                    // Paper end


        """);
        source.insert("after ItemEgg/a(World, EntityHuman, EnumHand)/if [1/2]", """
                world.playSound((EntityHuman) null, entityhuman.locX(), entityhuman.locY(), entityhuman.locZ(), SoundEffects.ENTITY_EGG_THROW, SoundCategory.PLAYERS, 0.5F, 0.4F / (ItemEgg.RANDOM.nextFloat() * 0.4F + 0.8F)); // CraftBukkit - from above
        """);
        source.insert("before ItemEgg/a(World, EntityHuman, EnumHand)/use this", """
                /* // Paper start - moved up
        """);
        source.insert("after ItemEgg/a(World, EntityHuman, EnumHand)/if [2/2]", """
                */ // Paper end
        """);
    }
}
