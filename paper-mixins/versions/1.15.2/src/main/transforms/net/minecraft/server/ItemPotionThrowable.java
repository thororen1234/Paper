package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ItemPotionThrowable implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after ItemPotionThrowable/a(World, EntityHuman, EnumHand)/call a", "after ItemPotionThrowable/a(World, EntityHuman, EnumHand)/call addEntity", """
                    // Paper start
                    com.destroystokyo.paper.event.player.PlayerLaunchProjectileEvent event = new com.destroystokyo.paper.event.player.PlayerLaunchProjectileEvent((org.bukkit.entity.Player) entityhuman.getBukkitEntity(), org.bukkit.craftbukkit.inventory.CraftItemStack.asCraftMirror(itemstack), (org.bukkit.entity.Projectile) entitypotion.getBukkitEntity());
                    if (event.callEvent() && world.addEntity(entitypotion)) {
                        if (event.shouldConsume() && !entityhuman.abilities.canInstantlyBuild) {
                            itemstack.subtract(1);
                        } else if (entityhuman instanceof EntityPlayer) {
                            ((EntityPlayer) entityhuman).getBukkitEntity().updateInventory();
                        }

                        entityhuman.b(StatisticList.ITEM_USED.b(this));
                    } else {
                        if (entityhuman instanceof EntityPlayer) {
                            ((EntityPlayer) entityhuman).getBukkitEntity().updateInventory();
                        }
                            return new InteractionResultWrapper<ItemStack>(EnumInteractionResult.FAIL, itemstack);
                    }
                    // Paper end
        """);
        source.insert("before ItemPotionThrowable/a(World, EntityHuman, EnumHand)/use this", """
                /* // Paper start - moved up
        """);
        source.insert("after ItemPotionThrowable/a(World, EntityHuman, EnumHand)/if [2/2]", """
                */ // Paper end
        """);
    }
}
