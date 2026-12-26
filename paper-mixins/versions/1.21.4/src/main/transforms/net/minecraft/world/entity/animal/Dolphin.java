package io.papermc.paper.transforms.net.minecraft.world.entity.animal;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Dolphin implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before Dolphin/getAgeScale()", """
            // CraftBukkit start - SPIGOT-6907: re-implement LivingEntity#setMaximumAir()
            @Override
            public int getDefaultMaxAirSupply() {
                return TOTAL_AIR_SUPPLY;
            }
            // CraftBukkit end

        """);
        source.replace("head Dolphin/getMaxAirSupply()/block", "tail Dolphin/getMaxAirSupply()", """
                return this.maxAirTicks; // CraftBukkit - SPIGOT-6907: re-implement LivingEntity#setMaximumAir()
        """);
        source.insert("before Dolphin/pickUpItem(ServerLevel, ItemEntity)/call onItemPickup", """
                        // CraftBukkit start - call EntityPickupItemEvent
                        if (org.bukkit.craftbukkit.event.CraftEventFactory.callEntityPickupItemEvent(this, entity, 0, false).isCancelled()) return;
                        item = entity.getItem(); // CraftBukkit- update ItemStack from event
                        // CraftBukkit end
        """);
        source.replace("Dolphin/pickUpItem(ServerLevel, ItemEntity)/call discard", """
                        entity.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.PICKUP); // CraftBukkit - add Bukkit remove cause
        """);
        source.replace("head Dolphin/DolphinSwimWithPlayerGoal/start()/block", "tail Dolphin/DolphinSwimWithPlayerGoal/start()", """
                    this.player.addEffect(new MobEffectInstance(MobEffects.DOLPHINS_GRACE, 100), this.dolphin, org.bukkit.event.entity.EntityPotionEffectEvent.Cause.DOLPHIN); // CraftBukkit
        """);
        source.replace("Dolphin/DolphinSwimWithPlayerGoal/tick()/call addEffect", """
                        this.player.addEffect(new MobEffectInstance(MobEffects.DOLPHINS_GRACE, 100), this.dolphin, org.bukkit.event.entity.EntityPotionEffectEvent.Cause.DOLPHIN); // CraftBukkit
        """);
        source.replace("Dolphin/PlayWithItemsGoal/drop(ItemStack)/call addFreshEntity", """
                        Dolphin.this.spawnAtLocation(getServerLevel(Dolphin.this), itemEntity); // Paper - Call EntityDropItemEvent
        """);
    }
}
