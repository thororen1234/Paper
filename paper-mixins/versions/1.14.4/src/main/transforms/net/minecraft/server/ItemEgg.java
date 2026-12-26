package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ItemEgg implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before ItemEgg/a(World, EntityHuman, EnumHand)/access abilities", """
                /* // Paper start - moved down
        """);
        source.insert("after ItemEgg/a(World, EntityHuman, EnumHand)/plus", """
                */ // Paper end
        """);
        source.replace("after ItemEgg/a(World, EntityHuman, EnumHand)/call a", "after ItemEgg/a(World, EntityHuman, EnumHand)/call addEntity", """
                    // Paper start
                    com.destroystokyo.paper.event.player.PlayerLaunchProjectileEvent event = new com.destroystokyo.paper.event.player.PlayerLaunchProjectileEvent((org.bukkit.entity.Player) entityhuman.getBukkitEntity(), org.bukkit.craftbukkit.inventory.CraftItemStack.asCraftMirror(itemstack), (org.bukkit.entity.Projectile) entityegg.getBukkitEntity());
                    if (event.callEvent() && world.addEntity(entityegg)) {
                        if (event.shouldConsume() && !entityhuman.abilities.canInstantlyBuild) {
                            itemstack.subtract(1);
                        } else if (entityhuman instanceof EntityPlayer) {
                            ((EntityPlayer) entityhuman).getBukkitEntity().updateInventory();
                        }

                        world.playSound((EntityHuman) null, entityhuman.locX, entityhuman.locY, entityhuman.locZ, SoundEffects.ENTITY_EGG_THROW, SoundCategory.PLAYERS, 0.5F, 0.4F / (Entity.SHARED_RANDOM.nextFloat() * 0.4F + 0.8F));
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
