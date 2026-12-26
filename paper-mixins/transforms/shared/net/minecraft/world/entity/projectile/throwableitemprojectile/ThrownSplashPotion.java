package io.papermc.paper.transforms.net.minecraft.world.entity.projectile.throwableitemprojectile;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ThrownSplashPotion implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("ThrownSplashPotion/onHitAsPotion(ServerLevel, ItemStack, HitResult)/level", """
            public boolean onHitAsPotion(final ServerLevel level, final ItemStack potionItem, final @org.jspecify.annotations.Nullable HitResult hitResult) { // Paper - More projectile API
        """);
        source.replace("ThrownSplashPotion/onHitAsPotion(ServerLevel, ItemStack, HitResult)/call move", """
                AABB potionAabb = hitResult == null ? this.getBoundingBox() : this.getBoundingBox().move(hitResult.getLocation().subtract(this.position())); // Paper - More projectile API
        """);
        source.insert("before ThrownSplashPotion/onHitAsPotion(ServerLevel, ItemStack, HitResult)/call computeMargin", """
                java.util.Map<org.bukkit.entity.LivingEntity, Double> affected = new java.util.HashMap<>(); // CraftBukkit
        """);
        source.replace("before ThrownSplashPotion/onHitAsPotion(ServerLevel, ItemStack, HitResult)/call sqrt", "before ThrownSplashPotion/onHitAsPotion(ServerLevel, ItemStack, HitResult)/effectInstance", """
                                double scale = 1.0 - Math.sqrt(dist) / 4.0; // Paper - diff on change, used when calling the splash event for water splash potions
                                // CraftBukkit start
                                affected.put(entity.getBukkitEntity(), scale);
                            }
                        }
                    }
                }
                org.bukkit.event.entity.PotionSplashEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callPotionSplashEvent(this, hitResult, affected);
                if (!event.isCancelled() && !entities.isEmpty()) { // do not process effects if there are no effects to process
                    Entity effectSource = this.getEffectSource();
                    for (org.bukkit.entity.LivingEntity victim : event.getAffectedEntities()) {
                        if (!(victim instanceof org.bukkit.craftbukkit.entity.CraftLivingEntity craftLivingEntity)) {
                            continue;
                        }
                        LivingEntity entity = craftLivingEntity.getHandle();
                        double scale = event.getIntensity(victim);
                        {
                            {
                        // CraftBukkit end
        """);
        source.replace("ThrownSplashPotion/onHitAsPotion(ServerLevel, ItemStack, HitResult)/call addEffect", """
                                            entity.addEffect(newEffect, effectSource, org.bukkit.event.entity.EntityPotionEffectEvent.Cause.POTION_SPLASH); // CraftBukkit
        """);
        source.insert("tail ThrownSplashPotion/onHitAsPotion(ServerLevel, ItemStack, HitResult)", """
                return !event.isCancelled(); // Paper - Fix potions splash events
        """);
    }
}
