package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ItemLingeringPotion implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after ItemLingeringPotion/a(World, EntityHuman, EnumHand)/itemstack", """
                /* // Paper start
        """);
        source.insert("before ItemLingeringPotion/a(World, EntityHuman, EnumHand)/if", """
                */ // Paper end
        """);
        source.insert("before ItemLingeringPotion/a(World, EntityHuman, EnumHand)/entitypotion", """

                    // Paper start - ensure stack count matches vanilla behavior without modifying original stack yet
                    ItemStack itemstack1 = itemstack.cloneItemStack();
                    if (!entityhuman.abilities.canInstantlyBuild) {
                        itemstack1.setCount(1);
                    }
                    // Paper end
        """);
        source.replace("after ItemLingeringPotion/a(World, EntityHuman, EnumHand)/call a", "after ItemLingeringPotion/a(World, EntityHuman, EnumHand)/call addEntity", """
                    // Paper start
                    com.destroystokyo.paper.event.player.PlayerLaunchProjectileEvent event = new com.destroystokyo.paper.event.player.PlayerLaunchProjectileEvent((org.bukkit.entity.Player) entityhuman.getBukkitEntity(), org.bukkit.craftbukkit.inventory.CraftItemStack.asCraftMirror(itemstack), (org.bukkit.entity.Projectile) entitypotion.getBukkitEntity());
                    if (event.callEvent() && world.addEntity(entitypotion)) {
                        if (event.shouldConsume() && !entityhuman.abilities.canInstantlyBuild) {
                            itemstack.subtract(1);
                        } else if (entityhuman instanceof EntityPlayer) {
                            ((EntityPlayer) entityhuman).getBukkitEntity().updateInventory();
                        }

                        world.playSound((EntityHuman) null, entityhuman.locX, entityhuman.locY, entityhuman.locZ, SoundEffects.ENTITY_LINGERING_POTION_THROW, SoundCategory.NEUTRAL, 0.5F, 0.4F / (Entity.SHARED_RANDOM.nextFloat() * 0.4F + 0.8F));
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
