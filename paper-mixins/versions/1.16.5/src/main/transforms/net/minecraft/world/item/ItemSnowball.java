package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ItemSnowball implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("ItemSnowball/a(World, EntityHuman, EnumHand)/plus", """
                // CraftBukkit - moved down
                // world.playSound((EntityHuman) null, entityhuman.locX(), entityhuman.locY(), entityhuman.locZ(), SoundEffects.ENTITY_SNOWBALL_THROW, SoundCategory.NEUTRAL, 0.5F, 0.4F / (ItemSnowball.RANDOM.nextFloat() * 0.4F + 0.8F));
        """);
        source.replace("ItemSnowball/a(World, EntityHuman, EnumHand)/call addEntity", """
                    // Paper start
                    com.destroystokyo.paper.event.player.PlayerLaunchProjectileEvent event = new com.destroystokyo.paper.event.player.PlayerLaunchProjectileEvent((org.bukkit.entity.Player) entityhuman.getBukkitEntity(), org.bukkit.craftbukkit.inventory.CraftItemStack.asCraftMirror(itemstack), (org.bukkit.entity.Projectile) entitysnowball.getBukkitEntity());
                    if (event.callEvent() && world.addEntity(entitysnowball)) {
                        if (event.shouldConsume() && !entityhuman.abilities.canInstantlyBuild) {
                            // Paper end
                            itemstack.subtract(1);
                        } else if (entityhuman instanceof net.minecraft.server.level.EntityPlayer) {  // Paper
                            ((net.minecraft.server.level.EntityPlayer) entityhuman).getBukkitEntity().updateInventory();  // Paper
                        }

                        world.playSound((EntityHuman) null, entityhuman.locX(), entityhuman.locY(), entityhuman.locZ(), SoundEffects.ENTITY_SNOWBALL_THROW, SoundCategory.NEUTRAL, 0.5F, 0.4F / (ItemSnowball.RANDOM.nextFloat() * 0.4F + 0.8F));
                    } else { // Paper
                        if (entityhuman instanceof net.minecraft.server.level.EntityPlayer) ((net.minecraft.server.level.EntityPlayer) entityhuman).getBukkitEntity().updateInventory(); // Paper
                        return new InteractionResultWrapper<ItemStack>(net.minecraft.world.EnumInteractionResult.FAIL, itemstack); // Paper
                    }
        """);
        source.insert("after ItemSnowball/a(World, EntityHuman, EnumHand)/if [1/2]", """
                // CraftBukkit end
        """);
        source.insert("after ItemSnowball/a(World, EntityHuman, EnumHand)/use this", """
                // CraftBukkit start - moved up
                /*
        """);
        source.insert("after ItemSnowball/a(World, EntityHuman, EnumHand)/if [2/2]", """
                */
        """);
    }
}
