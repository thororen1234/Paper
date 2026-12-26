package io.papermc.paper.transforms.net.minecraft.world.entity.projectile;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ThrownPotion implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after ThrownPotion/onHit(HitResult)/call onHit", """
                // Paper start - More projectile API
                this.splash(hitResult);
            }
            public void splash(@org.jetbrains.annotations.Nullable HitResult hitResult) {
                // Paper end - More projectile API
        """);
        source.insert("after ThrownPotion/onHit(HitResult)/flag", """
                    boolean showParticles = true; // Paper
        """);
        source.replace("ThrownPotion/onHit(HitResult)/call applyWater", """
                        showParticles = this.applyWater(); // Paper
        """);
        source.replace("after ThrownPotion/onHit(HitResult)/call isLingering", "after ThrownPotion/onHit(HitResult)/call makeAreaOfEffectCloud", """
                            showParticles = this.makeAreaOfEffectCloud(itemstack, potionregistry); // Paper
        """);
        source.replace("ThrownPotion/onHit(HitResult)/type_cast", """
                            showParticles = this.applySplash(list, hitResult != null && hitResult.getType() == HitResult.Type.ENTITY ? ((EntityHitResult) hitResult).getEntity() : null); // Paper - nullable hitResult
        """);
        source.insert("before ThrownPotion/onHit(HitResult)/i", """
                    if (showParticles) { // Paper
        """);
        source.insert("after ThrownPotion/onHit(HitResult)/call getColor", """
                    } // Paper
        """);
        source.replace("before ThrownPotion/applyWater()", "head ThrownPotion/applyWater()", """
            private static final Predicate<net.minecraft.world.entity.LivingEntity> APPLY_WATER_GET_ENTITIES_PREDICATE = ThrownPotion.WATER_SENSITIVE_OR_ON_FIRE.or(Axolotl.class::isInstance); // Paper
            private boolean applyWater() { // Paper
        """);
        source.replace("ThrownPotion/applyWater()/list", """
                // Paper start
                List<net.minecraft.world.entity.LivingEntity> list = this.level.getEntitiesOfClass(net.minecraft.world.entity.LivingEntity.class, axisalignedbb, ThrownPotion.APPLY_WATER_GET_ENTITIES_PREDICATE);
                Map<LivingEntity, Double> affected = new HashMap<>();
                java.util.Set<LivingEntity> rehydrate = new java.util.HashSet<>();
                java.util.Set<LivingEntity> extinguish = new java.util.HashSet<>();
        """);
        source.insert("before ThrownPotion/applyWater()/d0", """
                    if (entityliving instanceof Axolotl axolotl) {
                        rehydrate.add(((org.bukkit.entity.Axolotl) axolotl.getBukkitEntity()));
                    }
        """);
        source.replace("ThrownPotion/applyWater()/call hurt", """
                            affected.put(entityliving.getBukkitLivingEntity(), 1.0);
        """);
        source.replace("after ThrownPotion/applyWater()/call isAlive", "after ThrownPotion/applyWater()/call extinguishFire", """
                            extinguish.add(entityliving.getBukkitLivingEntity());
        """);
        source.replace("before ThrownPotion/applyWater()/list1", "after ThrownPotion/applyWater()/call rehydrate", """
                io.papermc.paper.event.entity.WaterBottleSplashEvent event = new io.papermc.paper.event.entity.WaterBottleSplashEvent(
                    (org.bukkit.entity.ThrownPotion) this.getBukkitEntity(), affected, rehydrate, extinguish
                );
                if (event.callEvent()) {
                    for (LivingEntity affectedEntity : event.getToDamage()) {
                        ((CraftLivingEntity) affectedEntity).getHandle().hurt(this.damageSources().indirectMagic(this, this.getOwner()), 1.0F);
                    }
                    for (LivingEntity toExtinguish : event.getToExtinguish()) {
                        ((CraftLivingEntity) toExtinguish).getHandle().extinguishFire();
                    }
                    for (LivingEntity toRehydrate : event.getToRehydrate()) {
                        if (((CraftLivingEntity) toRehydrate).getHandle() instanceof Axolotl axolotl) {
                            axolotl.rehydrate();
                        }
                    }
                    // Paper end
        """);
        source.insert("after ThrownPotion/applyWater()/block [6/6]", """
                return !event.isCancelled(); // Paper
        """);
        source.replace("before ThrownPotion/applySplash(List<MobEffectInstance>, Entity)", "head ThrownPotion/applySplash(List<MobEffectInstance>, Entity)", """
            private boolean applySplash(List<MobEffectInstance> statusEffects, @Nullable Entity entity) { // Paper
        """);
        source.insert("before ThrownPotion/applySplash(List<MobEffectInstance>, Entity)/use entity", """
                                // Paper - diff on change, used when calling the splash event for water splash potions
        """);
        source.insert("after ThrownPotion/applySplash(List<MobEffectInstance>, Entity)/if [5/10]", """
                return !event.isCancelled(); // Paper
        """);
        source.replace("before ThrownPotion/makeAreaOfEffectCloud(ItemStack, Potion)", "head ThrownPotion/makeAreaOfEffectCloud(ItemStack, Potion)", """
            private boolean makeAreaOfEffectCloud(ItemStack stack, Potion potion) { // Paper
        """);
        source.insert("before ThrownPotion/makeAreaOfEffectCloud(ItemStack, Potion)/while_loop", """
                boolean noEffects = potion.getEffects().isEmpty(); // Paper
        """);
        source.insert("after ThrownPotion/makeAreaOfEffectCloud(ItemStack, Potion)/call addEffect", """
                    noEffects = false; // Paper
        """);
        source.replace("after ThrownPotion/makeAreaOfEffectCloud(ItemStack, Potion)/event", "after ThrownPotion/makeAreaOfEffectCloud(ItemStack, Potion)/conditional_or", """
                if (!(event.isCancelled() || entityareaeffectcloud.isRemoved() || (noEffects && entityareaeffectcloud.effects.isEmpty() && entityareaeffectcloud.getPotion().getEffects().isEmpty()))) { // Paper - don't spawn area effect cloud if the effects were empty and not changed during the event handling
        """);
        source.insert("tail ThrownPotion/makeAreaOfEffectCloud(ItemStack, Potion)", """
                return !event.isCancelled(); // Paper
        """);
    }
}
