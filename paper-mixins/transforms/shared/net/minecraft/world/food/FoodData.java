package io.papermc.paper.transforms.net.minecraft.world.food;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class FoodData implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after FoodData/tickTimer", """
            // CraftBukkit start
            public int saturatedRegenRate = FoodConstants.HEALTH_TICK_COUNT_SATURATED;
            public int unsaturatedRegenRate = FoodConstants.HEALTH_TICK_COUNT;
            public int starvationRate = FoodConstants.HEALTH_TICK_COUNT;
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
        source.replace("FoodData/tick(ServerPlayer)/call max [2/2]", """
                        // CraftBukkit start
                        org.bukkit.event.entity.FoodLevelChangeEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callFoodLevelChangeEvent(player, Math.max(this.foodLevel - 1, 0));

                        if (!event.isCancelled()) {
                            this.foodLevel = event.getFoodLevel();
                        }

                        player.connection.send(new net.minecraft.network.protocol.game.ClientboundSetHealthPacket(player.getBukkitEntity().getScaledHealth(), this.foodLevel, this.saturationLevel));
                        // CraftBukkit end
        """);
        source.replace("FoodData/tick(ServerPlayer)/access HEALTH_TICK_COUNT_SATURATED", """
                    if (this.tickTimer >= this.saturatedRegenRate) { // CraftBukkit
        """);
        if (source.version().equals("26.3")) {
            source.replace("before FoodData/tick(ServerPlayer)/divide", "after FoodData/tick(ServerPlayer)/call addExhaustion [1/2]", """
                            player.heal(saturationSpent / 6.0F, org.bukkit.event.entity.EntityRegainHealthEvent.RegainReason.SATIATED, true); // CraftBukkit - added RegainReason // Paper - This is fast regen
                            // this.addExhaustion(saturationSpent); // CraftBukkit - EntityExhaustionEvent
                            player.causeFoodExhaustion(saturationSpent, org.bukkit.event.entity.EntityExhaustionEvent.ExhaustionReason.REGEN); // CraftBukkit - EntityExhaustionEvent
            """);
            source.replace("before FoodData/tick(ServerPlayer)/greater_than_equal [4/5]", "after FoodData/tick(ServerPlayer)/call addExhaustion [2/2]", """
                        if (this.tickTimer >= this.unsaturatedRegenRate) { // CraftBukkit - add regen rate manipulation
                            player.heal(1.0F, org.bukkit.event.entity.EntityRegainHealthEvent.RegainReason.SATIATED); // CraftBukkit - added RegainReason
                            // this.addExhaustion(6.0F); // CraftBukkit - EntityExhaustionEvent
                            player.causeFoodExhaustion(player.level().spigotConfig.regenExhaustion, org.bukkit.event.entity.EntityExhaustionEvent.ExhaustionReason.REGEN); // CraftBukkit - EntityExhaustionEvent // Spigot - Change to use configurable value
            """);
        } else {
            source.replace("before FoodData/tick(ServerPlayer)/divide", "after FoodData/tick(ServerPlayer)/call addExhaustion [1/2]", """
                            player.healNaturally(saturationSpent / 6.0F, org.bukkit.event.entity.EntityRegainHealthEvent.RegainReason.SATIATED, true); // CraftBukkit - added RegainReason // Paper - This is fast regen
                            player.causeFoodExhaustion(saturationSpent, org.bukkit.event.entity.EntityExhaustionEvent.ExhaustionReason.REGEN); // CraftBukkit - EntityExhaustionEvent
            """);
            source.replace("before FoodData/tick(ServerPlayer)/greater_than_equal [4/5]", "after FoodData/tick(ServerPlayer)/call addExhaustion [2/2]", """
                        if (this.tickTimer >= this.unsaturatedRegenRate) { // CraftBukkit - add regen rate manipulation
                            player.healNaturally(1.0F, org.bukkit.event.entity.EntityRegainHealthEvent.RegainReason.SATIATED); // CraftBukkit - added RegainReason
                            player.causeFoodExhaustion(player.level().paperConfig().hunger.regenExhaustion, org.bukkit.event.entity.EntityExhaustionEvent.ExhaustionReason.REGEN); // CraftBukkit - EntityExhaustionEvent // Spigot - Change to use configurable value
            """);
        }
        source.replace("FoodData/tick(ServerPlayer)/greater_than_equal [5/5]", """
                    if (this.tickTimer >= this.starvationRate) { // CraftBukkit - add regen rate manipulation
        """);
    }
}
