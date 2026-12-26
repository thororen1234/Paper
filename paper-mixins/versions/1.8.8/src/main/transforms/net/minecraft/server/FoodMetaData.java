package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class FoodMetaData implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before FoodMetaData/e", """
            private EntityHuman entityhuman; // CraftBukkit
        """);
        source.replace("tail FoodMetaData/<init>()", "head FoodMetaData/<init>()", """
            public FoodMetaData() { throw new AssertionError("Whoopsie, we missed the bukkit."); } // CraftBukkit start - throw an error

            // CraftBukkit start - added EntityHuman constructor
            public FoodMetaData(EntityHuman entityhuman) {
                org.apache.commons.lang.Validate.notNull(entityhuman);
                this.entityhuman = entityhuman;
            }
            // CraftBukkit end
        """);
        source.replace("head FoodMetaData/a(ItemFood, ItemStack)", "tail FoodMetaData/a(ItemFood, ItemStack)", """
                // CraftBukkit start
                int oldFoodLevel = foodLevel;

                org.bukkit.event.entity.FoodLevelChangeEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callFoodLevelChangeEvent(entityhuman, itemfood.getNutrition(itemstack) + oldFoodLevel);

                if (!event.isCancelled()) {
                    this.eat(event.getFoodLevel() - oldFoodLevel, itemfood.getSaturationModifier(itemstack));
                }

                ((EntityPlayer) entityhuman).playerConnection.sendPacket(new PacketPlayOutUpdateHealth(((EntityPlayer) entityhuman).getBukkitEntity().getScaledHealth(), entityhuman.getFoodData().foodLevel, entityhuman.getFoodData().saturationLevel));
                // CraftBukkit end
        """);
        source.replace("after FoodMetaData/a(EntityHuman)/not_equal_to", "tail FoodMetaData/a(EntityHuman)/block [4/10]", """
                        // CraftBukkit start
                        org.bukkit.event.entity.FoodLevelChangeEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callFoodLevelChangeEvent(entityhuman, Math.max(this.foodLevel - 1, 0));

                        if (!event.isCancelled()) {
                            this.foodLevel = event.getFoodLevel();
                        }

                        ((EntityPlayer) entityhuman).playerConnection.sendPacket(new PacketPlayOutUpdateHealth(((EntityPlayer) entityhuman).getBukkitEntity().getScaledHealth(), this.foodLevel, this.saturationLevel));
                        // CraftBukkit end
        """);
        source.replace("before FoodMetaData/a(EntityHuman)/call heal", "after FoodMetaData/a(EntityHuman)/call a", """
                        // CraftBukkit - added RegainReason
                        entityhuman.heal(1.0F, org.bukkit.event.entity.EntityRegainHealthEvent.RegainReason.SATIATED);
                        this.a(entityhuman.world.spigotConfig.regenExhaustion); // Spigot - Change to use configurable value
        """);
    }
}
