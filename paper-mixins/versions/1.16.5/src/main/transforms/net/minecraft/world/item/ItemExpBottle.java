package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ItemExpBottle implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before access SoundCategory", """
        import net.minecraft.server.level.EntityPlayer;
        """);
        source.insert("after access EnumHand", """
        import net.minecraft.world.EnumInteractionResult;
        """);
        source.insert("before access player", """
        import net.minecraft.world.entity.Entity;
        """);
        source.replace("ItemExpBottle/a(World, EntityHuman, EnumHand)/plus", """
                //world.playSound((EntityHuman) null, entityhuman.locX(), entityhuman.locY(), entityhuman.locZ(), SoundEffects.ENTITY_EXPERIENCE_BOTTLE_THROW, SoundCategory.NEUTRAL, 0.5F, 0.4F / (ItemExpBottle.RANDOM.nextFloat() * 0.4F + 0.8F));  // Paper - moved down
        """);
        source.replace("after ItemExpBottle/a(World, EntityHuman, EnumHand)/unary_minus", "after ItemExpBottle/a(World, EntityHuman, EnumHand)/call addEntity", """
                    // Paper start
                    com.destroystokyo.paper.event.player.PlayerLaunchProjectileEvent event = new com.destroystokyo.paper.event.player.PlayerLaunchProjectileEvent((org.bukkit.entity.Player) entityhuman.getBukkitEntity(), org.bukkit.craftbukkit.inventory.CraftItemStack.asCraftMirror(itemstack), (org.bukkit.entity.Projectile) entitythrownexpbottle.getBukkitEntity());
                    if (event.callEvent() && world.addEntity(entitythrownexpbottle)) {
                        if (event.shouldConsume() && !entityhuman.abilities.canInstantlyBuild) {
                            itemstack.subtract(1);
                        } else if (entityhuman instanceof EntityPlayer) {
                            ((EntityPlayer) entityhuman).getBukkitEntity().updateInventory();
                        }

                        world.playSound((EntityHuman) null, entityhuman.locX(), entityhuman.locY(), entityhuman.locZ(), SoundEffects.ENTITY_EXPERIENCE_BOTTLE_THROW, SoundCategory.NEUTRAL, 0.5F, 0.4F / (Entity.SHARED_RANDOM.nextFloat() * 0.4F + 0.8F));
                        entityhuman.b(StatisticList.ITEM_USED.b(this));
                    } else {
                        if (entityhuman instanceof EntityPlayer) {
                            ((EntityPlayer) entityhuman).getBukkitEntity().updateInventory();
                        }
                            return new InteractionResultWrapper<ItemStack>(EnumInteractionResult.FAIL, itemstack);
                    }
                    // Paper end
        """);
        source.insert("before ItemExpBottle/a(World, EntityHuman, EnumHand)/use this", """
                /* // Paper start - moved up
        """);
        source.insert("after ItemExpBottle/a(World, EntityHuman, EnumHand)/if [2/2]", """
                */ // Paper end
        """);
    }
}
