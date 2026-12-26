package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ItemSnowball implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("ItemSnowball/a(World, EntityHuman, EnumHand)/plus", """
                // CraftBukkit - moved down
                // world.playSound((EntityHuman) null, entityhuman.locX(), entityhuman.locY(), entityhuman.locZ(), SoundEffects.ENTITY_SNOWBALL_THROW, SoundCategory.NEUTRAL, 0.5F, 0.4F / (ItemSnowball.i.nextFloat() * 0.4F + 0.8F));
        """);
        source.replace("after ItemSnowball/a(World, EntityHuman, EnumHand)/call a", "after ItemSnowball/a(World, EntityHuman, EnumHand)/call addEntity", """
                    // Paper start
                    com.destroystokyo.paper.event.player.PlayerLaunchProjectileEvent event = new com.destroystokyo.paper.event.player.PlayerLaunchProjectileEvent((org.bukkit.entity.Player) entityhuman.getBukkitEntity(), org.bukkit.craftbukkit.inventory.CraftItemStack.asCraftMirror(itemstack), (org.bukkit.entity.Projectile) entitysnowball.getBukkitEntity());
                    if (event.callEvent() && world.addEntity(entitysnowball)) {
                        if (event.shouldConsume() && !entityhuman.abilities.canInstantlyBuild) {
                            itemstack.subtract(1);
                        } else if (entityhuman instanceof EntityPlayer) {
                            ((EntityPlayer) entityhuman).getBukkitEntity().updateInventory();
                        }

                        world.playSound((EntityHuman) null, entityhuman.locX(), entityhuman.locY(), entityhuman.locZ(), SoundEffects.ENTITY_SNOWBALL_THROW, SoundCategory.NEUTRAL, 0.5F, 0.4F / (Entity.SHARED_RANDOM.nextFloat() * 0.4F + 0.8F));
                        entityhuman.b(StatisticList.ITEM_USED.b(this));
                    } else {
                        if (entityhuman instanceof EntityPlayer) {
                            ((EntityPlayer) entityhuman).getBukkitEntity().updateInventory();
                        }
                        return new InteractionResultWrapper<ItemStack>(EnumInteractionResult.FAIL, itemstack);
                    }
        """);
        source.insert("after ItemSnowball/a(World, EntityHuman, EnumHand)/if [1/2]", """
                // CraftBukkit end
        """);
        source.replace("ItemSnowball/a(World, EntityHuman, EnumHand)/use this", """
        //        entityhuman.b(StatisticList.ITEM_USED.b(this)); // Paper - moved up
                // CraftBukkit start - moved up
                /*
        """);
        source.insert("after ItemSnowball/a(World, EntityHuman, EnumHand)/if [2/2]", """
                */
        """);
    }
}
