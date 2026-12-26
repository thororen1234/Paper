package io.papermc.paper.transforms.net.minecraft.world.food;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class FoodMetaData implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before FoodMetaData", """
        // CraftBukkit start
        import net.minecraft.network.protocol.game.PacketPlayOutUpdateHealth;
        import net.minecraft.server.level.EntityPlayer;
        // CraftBukkit end

        """);
        source.insert("before FoodMetaData/e", """
            // CraftBukkit start
            private EntityHuman entityhuman;
            public int saturatedRegenRate = 10;
            public int unsaturatedRegenRate = 80;
            public int starvationRate = 80;
            // CraftBukkit end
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
        source.insert("after FoodMetaData/a(Item, ItemStack)/foodinfo", """
                    // CraftBukkit start
                    int oldFoodLevel = foodLevel;
        """);
        source.replace("FoodMetaData/a(Item, ItemStack)/call eat", """
                    org.bukkit.event.entity.FoodLevelChangeEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callFoodLevelChangeEvent(entityhuman, foodinfo.getNutrition() + oldFoodLevel, itemstack);

                    if (!event.isCancelled()) {
                        this.eat(event.getFoodLevel() - oldFoodLevel, foodinfo.getSaturationModifier());
                    }

                    ((EntityPlayer) entityhuman).getBukkitEntity().sendHealthUpdate();
                    // CraftBukkit end
        """);
        source.replace("after FoodMetaData/a(EntityHuman)/not_equal_to", "tail FoodMetaData/a(EntityHuman)/block [4/12]", """
                        // CraftBukkit start
                        org.bukkit.event.entity.FoodLevelChangeEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callFoodLevelChangeEvent(entityhuman, Math.max(this.foodLevel - 1, 0));

                        if (!event.isCancelled()) {
                            this.foodLevel = event.getFoodLevel();
                        }

                        ((EntityPlayer) entityhuman).playerConnection.sendPacket(new PacketPlayOutUpdateHealth(((EntityPlayer) entityhuman).getBukkitEntity().getScaledHealth(), this.foodLevel, this.saturationLevel));
                        // CraftBukkit end
        """);
        source.replace("before FoodMetaData/a(EntityHuman)/if [5/10]", "before FoodMetaData/a(EntityHuman)/f", """
                    if (this.foodTickTimer >= this.saturatedRegenRate) { // CraftBukkit
        """);
        source.replace("before FoodMetaData/a(EntityHuman)/divide", "after FoodMetaData/a(EntityHuman)/call a [1/2]", """
                        entityhuman.heal(f / 6.0F, org.bukkit.event.entity.EntityRegainHealthEvent.RegainReason.SATIATED, true); // CraftBukkit - added RegainReason // Paper - This is fast regen
                        // this.a(f); CraftBukkit - EntityExhaustionEvent
                        entityhuman.applyExhaustion(f, org.bukkit.event.entity.EntityExhaustionEvent.ExhaustionReason.REGEN); // CraftBukkit - EntityExhaustionEvent
        """);
        source.replace("before FoodMetaData/a(EntityHuman)/if [7/10]", "after FoodMetaData/a(EntityHuman)/call a [2/2]", """
                    if (this.foodTickTimer >= this.unsaturatedRegenRate) { // CraftBukkit - add regen rate manipulation
                        entityhuman.heal(1.0F, org.bukkit.event.entity.EntityRegainHealthEvent.RegainReason.SATIATED); // CraftBukkit - added RegainReason
                        // this.a(6.0F); CraftBukkit - EntityExhaustionEvent
                        entityhuman.applyExhaustion(entityhuman.world.spigotConfig.regenExhaustion, org.bukkit.event.entity.EntityExhaustionEvent.ExhaustionReason.REGEN); // CraftBukkit - EntityExhaustionEvent // Spigot - Change to use configurable value
        """);
        source.replace("before FoodMetaData/a(EntityHuman)/if [9/10]", "before FoodMetaData/a(EntityHuman)/equal_to", """
                    if (this.foodTickTimer >= this.starvationRate) { // CraftBukkit - add regen rate manipulation
        """);
    }
}
