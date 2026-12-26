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
            public void splash(@Nullable HitResult hitResult) {
                // Paper end - More projectile API
        """);
        source.insert("after ThrownPotion/onHit(HitResult)/flag", """
                    boolean showParticles = true; // Paper - Fix potions splash events
        """);
        source.replace("ThrownPotion/onHit(HitResult)/call applyWater", """
                        showParticles = this.applyWater(hitResult); // Paper - Fix potions splash events
        """);
        source.replace("after ThrownPotion/onHit(HitResult)/call isLingering", "after ThrownPotion/onHit(HitResult)/call makeAreaOfEffectCloud", """
                            showParticles = this.makeAreaOfEffectCloud(itemstack, potionregistry, hitResult); // CraftBukkit - Pass MovingObjectPosition // Paper
        """);
        source.replace("ThrownPotion/onHit(HitResult)/type_cast", """
                            showParticles = this.applySplash(list, hitResult != null && hitResult.getType() == HitResult.Type.ENTITY ? ((EntityHitResult) hitResult).getEntity() : null, hitResult); // CraftBukkit - Pass MovingObjectPosition // Paper - More projectile API
        """);
        source.insert("before ThrownPotion/onHit(HitResult)/i", """
                    if (showParticles) { // Paper - Fix potions splash events
        """);
        source.insert("after ThrownPotion/onHit(HitResult)/call getColor", """
                    } // Paper - Fix potions splash events
        """);
        source.replace("before ThrownPotion/applyWater()", "head ThrownPotion/applyWater()", """
            private static final Predicate<net.minecraft.world.entity.LivingEntity> APPLY_WATER_GET_ENTITIES_PREDICATE = ThrownPotion.WATER_SENSITIVE_OR_ON_FIRE.or(Axolotl.class::isInstance); // Paper - Fix potions splash events
            private boolean applyWater(@Nullable HitResult hitResult) { // Paper - Fix potions splash events
        """);
        source.replace("ThrownPotion/applyWater()/list", """
                // Paper start - Fix potions splash events
                List<net.minecraft.world.entity.LivingEntity> list = this.level().getEntitiesOfClass(net.minecraft.world.entity.LivingEntity.class, axisalignedbb, ThrownPotion.APPLY_WATER_GET_ENTITIES_PREDICATE);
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
                io.papermc.paper.event.entity.WaterBottleSplashEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callWaterBottleSplashEvent(
                    this, hitResult, affected, rehydrate, extinguish
                );
                if (!event.isCancelled()) {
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
                    // Paper end - Fix potions splash events
        """);
        source.insert("after ThrownPotion/applyWater()/block [6/6]", """
                return !event.isCancelled(); // Paper - Fix potions splash events
        """);
        source.replace("before ThrownPotion/applySplash(List<MobEffectInstance>, Entity, HitResult)", "head ThrownPotion/applySplash(List<MobEffectInstance>, Entity, HitResult)", """
            private boolean applySplash(List<MobEffectInstance> list, @Nullable Entity entity, @Nullable HitResult position) { // CraftBukkit - Pass MovingObjectPosition // Paper - Fix potions splash events & More projectile API
        """);
        source.insert("before ThrownPotion/applySplash(List<MobEffectInstance>, Entity, HitResult)/use entity", """
                                // Paper - diff on change, used when calling the splash event for water splash potions
        """);
        source.insert("after ThrownPotion/applySplash(List<MobEffectInstance>, Entity, HitResult)/if [5/10]", """
                return !event.isCancelled(); // Paper - Fix potions splash events
        """);
        source.replace("before ThrownPotion/makeAreaOfEffectCloud(ItemStack, Potion, HitResult)", "head ThrownPotion/makeAreaOfEffectCloud(ItemStack, Potion, HitResult)", """
            private boolean makeAreaOfEffectCloud(ItemStack itemstack, Potion potionregistry, @Nullable HitResult position) { // CraftBukkit - Pass MovingObjectPosition // Paper - return boolean & More projectile API
        """);
        source.insert("before ThrownPotion/makeAreaOfEffectCloud(ItemStack, Potion, HitResult)/while_loop", """
                boolean noEffects = potionregistry.getEffects().isEmpty(); // Paper - Fix potions splash events
        """);
        source.insert("after ThrownPotion/makeAreaOfEffectCloud(ItemStack, Potion, HitResult)/call addEffect", """
                    noEffects = false; // Paper - Fix potions splash events
        """);
        source.replace("after ThrownPotion/makeAreaOfEffectCloud(ItemStack, Potion, HitResult)/event", "after ThrownPotion/makeAreaOfEffectCloud(ItemStack, Potion, HitResult)/conditional_or", """
                if (!(event.isCancelled() || entityareaeffectcloud.isRemoved() || (!event.allowsEmptyCreation() && (noEffects && entityareaeffectcloud.effects.isEmpty() && entityareaeffectcloud.getPotion().getEffects().isEmpty())))) { // Paper - don't spawn area effect cloud if the effects were empty and not changed during the event handling
        """);
        source.insert("tail ThrownPotion/makeAreaOfEffectCloud(ItemStack, Potion, HitResult)", """
                return !event.isCancelled(); // Paper - Fix potions splash events
        """);
        source.replace("before ThrownPotion/dowseFire(BlockPos)/call defaultBlockState", "before ThrownPotion/dowseFire(BlockPos)/call destroyBlock", """
                    if (CraftEventFactory.callEntityChangeBlockEvent(this, pos, iblockdata.getFluidState().createLegacyBlock())) { // Paper - fix wrong block state
        """);
    }
}
