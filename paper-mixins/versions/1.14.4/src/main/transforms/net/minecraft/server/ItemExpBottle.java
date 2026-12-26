package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ItemExpBottle implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after ItemExpBottle/a(World, EntityHuman, EnumHand)/itemstack", "before ItemExpBottle/a(World, EntityHuman, EnumHand)/access abilities", """
                /* // Paper start
        """);
        source.insert("after ItemExpBottle/a(World, EntityHuman, EnumHand)/plus", """
                */ // Paper end
        """);
        source.replace("after ItemExpBottle/a(World, EntityHuman, EnumHand)/call a", "after ItemExpBottle/a(World, EntityHuman, EnumHand)/call addEntity", """
                    // Paper start
                    com.destroystokyo.paper.event.player.PlayerLaunchProjectileEvent event = new com.destroystokyo.paper.event.player.PlayerLaunchProjectileEvent((org.bukkit.entity.Player) entityhuman.getBukkitEntity(), org.bukkit.craftbukkit.inventory.CraftItemStack.asCraftMirror(itemstack), (org.bukkit.entity.Projectile) entitythrownexpbottle.getBukkitEntity());
                    if (event.callEvent() && world.addEntity(entitythrownexpbottle)) {
                        if (event.shouldConsume() && !entityhuman.abilities.canInstantlyBuild) {
                            itemstack.subtract(1);
                        } else if (entityhuman instanceof EntityPlayer) {
                            ((EntityPlayer) entityhuman).getBukkitEntity().updateInventory();
                        }

                        world.playSound((EntityHuman) null, entityhuman.locX, entityhuman.locY, entityhuman.locZ, SoundEffects.ENTITY_EXPERIENCE_BOTTLE_THROW, SoundCategory.NEUTRAL, 0.5F, 0.4F / (Entity.SHARED_RANDOM.nextFloat() * 0.4F + 0.8F));
                    } else {
                        if (entityhuman instanceof EntityPlayer) {
                            ((EntityPlayer) entityhuman).getBukkitEntity().updateInventory();
                        }
                        return new InteractionResultWrapper(EnumInteractionResult.FAIL, itemstack);
                    }
                    // Paper end
        """);
    }
}
