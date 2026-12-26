package io.papermc.paper.transforms.net.minecraft.world.food;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class FoodData implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after FoodData/tickTimer", """
            // CraftBukkit start
            public int saturatedRegenRate = 10;
            public int unsaturatedRegenRate = 80;
            public int starvationRate = 80;
            // CraftBukkit end
        """);
        source.insert("before FoodData/tick(ServerPlayer)", """
            // CraftBukkit start
            public void eat(FoodProperties foodProperties, net.minecraft.world.item.ItemStack stack, ServerPlayer serverPlayer) {
                int oldFoodLevel = this.foodLevel;
                org.bukkit.event.entity.FoodLevelChangeEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callFoodLevelChangeEvent(serverPlayer, foodProperties.nutrition() + oldFoodLevel, stack);
                if (!event.isCancelled()) {
                    this.add(event.getFoodLevel() - oldFoodLevel, foodProperties.saturation());
                }
                serverPlayer.getBukkitEntity().sendHealthUpdate();
            }
            // CraftBukkit end

        """);
        source.replace("after FoodData/tick(ServerPlayer)/not_equal_to", "after FoodData/tick(ServerPlayer)/minus [2/2]", """
                        // CraftBukkit start
                        org.bukkit.event.entity.FoodLevelChangeEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callFoodLevelChangeEvent(player, Math.max(this.foodLevel - 1, 0));

                        if (!event.isCancelled()) {
                            this.foodLevel = event.getFoodLevel();
                        }

                        player.connection.send(new net.minecraft.network.protocol.game.ClientboundSetHealthPacket(player.getBukkitEntity().getScaledHealth(), this.foodLevel, this.saturationLevel));
                        // CraftBukkit end
        """);
        source.replace("before FoodData/tick(ServerPlayer)/if [5/10]", "before FoodData/tick(ServerPlayer)/min", """
                    if (this.tickTimer >= this.saturatedRegenRate) { // CraftBukkit
        """);
        source.replace("before FoodData/tick(ServerPlayer)/divide", "after FoodData/tick(ServerPlayer)/use min [2/2]", """
                        player.heal(min / 6.0F, org.bukkit.event.entity.EntityRegainHealthEvent.RegainReason.SATIATED, true); // CraftBukkit - added RegainReason // Paper - This is fast regen
                        // this.addExhaustion(min); CraftBukkit - EntityExhaustionEvent
                        player.causeFoodExhaustion(min, org.bukkit.event.entity.EntityExhaustionEvent.ExhaustionReason.REGEN); // CraftBukkit - EntityExhaustionEvent
        """);
        source.replace("before FoodData/tick(ServerPlayer)/if [7/10]", "after FoodData/tick(ServerPlayer)/use this [15/21]", """
                    if (this.tickTimer >= this.unsaturatedRegenRate) { // CraftBukkit - add regen rate manipulation
                        player.heal(1.0F, org.bukkit.event.entity.EntityRegainHealthEvent.RegainReason.SATIATED); // CraftBukkit - added RegainReason
                        // this.addExhaustion(6.0F); CraftBukkit - EntityExhaustionEvent
                        player.causeFoodExhaustion(player.level().spigotConfig.regenExhaustion, org.bukkit.event.entity.EntityExhaustionEvent.ExhaustionReason.REGEN); // CraftBukkit - EntityExhaustionEvent // Spigot - Change to use configurable value
        """);
        source.replace("before FoodData/tick(ServerPlayer)/if [9/10]", "before FoodData/tick(ServerPlayer)/equal_to", """
                    if (this.tickTimer >= this.starvationRate) { // CraftBukkit - add regen rate manipulation
        """);
    }
}
