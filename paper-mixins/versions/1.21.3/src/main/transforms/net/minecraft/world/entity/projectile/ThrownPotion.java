package io.papermc.paper.transforms.net.minecraft.world.entity.projectile;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ThrownPotion implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before ThrownPotion/onHit(HitResult)/world", """
                // Paper start - More projectile API
                this.splash(hitResult);
            }
            public void splash(@Nullable HitResult hitResult) {
                // Paper end - More projectile API
        """);
        source.replace("after ThrownPotion/onHit(HitResult)/world", "before ThrownPotion/onHit(HitResult)/use world", "");
        source.insert("before ThrownPotion/onHit(HitResult)/call is", """
                    boolean showParticles = true; // Paper - Fix potions splash events
        """);
        source.replace("ThrownPotion/onHit(HitResult)/call applyWater", """
                        showParticles = this.applyWater(worldserver, hitResult); // Paper - Fix potions splash events
        """);
        source.replace("ThrownPotion/onHit(HitResult)/call makeAreaOfEffectCloud", """
                            showParticles = this.makeAreaOfEffectCloud(potioncontents, hitResult); // CraftBukkit - Pass MovingObjectPosition // Paper
        """);
        source.replace("ThrownPotion/onHit(HitResult)/equal_to", """
                            showParticles = this.applySplash(worldserver, potioncontents.getAllEffects(), hitResult != null && hitResult.getType() == HitResult.Type.ENTITY ? ((EntityHitResult) hitResult).getEntity() : null, hitResult); // CraftBukkit - Pass MovingObjectPosition // Paper - More projectile API
        """);
        source.insert("before ThrownPotion/onHit(HitResult)/i", """
                    if (showParticles) { // Paper - Fix potions splash events
        """);
        source.insert("before ThrownPotion/onHit(HitResult)/access HIT", """
                    } // Paper - Fix potions splash events
        """);
        source.replace("before ThrownPotion/applyWater(ServerLevel)", "after ThrownPotion/applyWater(ServerLevel)/world", """
            private static final Predicate<net.minecraft.world.entity.LivingEntity> APPLY_WATER_GET_ENTITIES_PREDICATE = ThrownPotion.WATER_SENSITIVE_OR_ON_FIRE.or(Axolotl.class::isInstance); // Paper - Fix potions splash events
            private boolean applyWater(ServerLevel world, @Nullable HitResult hitResult) { // Paper - Fix potions splash events
        """);
        source.replace("ThrownPotion/applyWater(ServerLevel)/list", """
                // Paper start - Fix potions splash events
                List<net.minecraft.world.entity.LivingEntity> list = this.level().getEntitiesOfClass(net.minecraft.world.entity.LivingEntity.class, axisalignedbb, ThrownPotion.APPLY_WATER_GET_ENTITIES_PREDICATE);
                Map<LivingEntity, Double> affected = new HashMap<>();
                java.util.Set<LivingEntity> rehydrate = new java.util.HashSet<>();
                java.util.Set<LivingEntity> extinguish = new java.util.HashSet<>();
        """);
        source.insert("before ThrownPotion/applyWater(ServerLevel)/d0", """
                    if (entityliving instanceof Axolotl axolotl) {
                        rehydrate.add(((org.bukkit.entity.Axolotl) axolotl.getBukkitEntity()));
                    }
        """);
        source.replace("ThrownPotion/applyWater(ServerLevel)/use world", """
                            affected.put(entityliving.getBukkitLivingEntity(), 1.0);
        """);
        source.replace("ThrownPotion/applyWater(ServerLevel)/call extinguishFire", """
                            extinguish.add(entityliving.getBukkitLivingEntity());
        """);
        source.replace("before ThrownPotion/applyWater(ServerLevel)/list1", "after ThrownPotion/applyWater(ServerLevel)/use axolotl", """
                io.papermc.paper.event.entity.WaterBottleSplashEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callWaterBottleSplashEvent(
                    this, hitResult, affected, rehydrate, extinguish
                );
                if (!event.isCancelled()) {
                    for (LivingEntity affectedEntity : event.getToDamage()) {
                        ((CraftLivingEntity) affectedEntity).getHandle().hurtServer(world, this.damageSources().indirectMagic(this, this.getOwner()), 1.0F);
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
        source.insert("after ThrownPotion/applyWater(ServerLevel)/block [6/6]", """
                return !event.isCancelled(); // Paper - Fix potions splash events
        """);
        source.replace("before ThrownPotion/applySplash(ServerLevel, Iterable<MobEffectInstance>, Entity, HitResult)", "after ThrownPotion/applySplash(ServerLevel, Iterable<MobEffectInstance>, Entity, HitResult)/entity", """
            private boolean applySplash(ServerLevel worldserver, Iterable<MobEffectInstance> iterable, @Nullable Entity entity, @Nullable HitResult position) { // CraftBukkit - Pass MovingObjectPosition // Paper - Fix potions splash events & More projectile API
        """);
        source.insert("before ThrownPotion/applySplash(ServerLevel, Iterable<MobEffectInstance>, Entity, HitResult)/use entity", """
                                // Paper - diff on change, used when calling the splash event for water splash potions
        """);
        source.insert("after ThrownPotion/applySplash(ServerLevel, Iterable<MobEffectInstance>, Entity, HitResult)/if [5/10]", """
                return !event.isCancelled(); // Paper - Fix potions splash events
        """);
        source.replace("before ThrownPotion/makeAreaOfEffectCloud(PotionContents, HitResult)", "after ThrownPotion/makeAreaOfEffectCloud(PotionContents, HitResult)/position", """
            private boolean makeAreaOfEffectCloud(PotionContents potioncontents, @Nullable HitResult position) { // CraftBukkit - Pass MovingObjectPosition // Paper - More projectile API
        """);
        source.insert("after ThrownPotion/makeAreaOfEffectCloud(PotionContents, HitResult)/use potioncontents", """
                boolean noEffects = potioncontents.hasEffects(); // Paper - Fix potions splash events
        """);
        source.replace("ThrownPotion/makeAreaOfEffectCloud(PotionContents, HitResult)/use event", """
                if (!(event.isCancelled() || entityareaeffectcloud.isRemoved() || (!event.allowsEmptyCreation() && (noEffects && !entityareaeffectcloud.potionContents.hasEffects())))) { // Paper - don't spawn area effect cloud if the effects were empty and not changed during the event handling
        """);
        source.insert("tail ThrownPotion/makeAreaOfEffectCloud(PotionContents, HitResult)", """
                return !event.isCancelled(); // Paper - Fix potions splash events
        """);
        source.replace("ThrownPotion/dowseFire(BlockPos)/access AIR", """
                    if (CraftEventFactory.callEntityChangeBlockEvent(this, pos, iblockdata.getFluidState().createLegacyBlock())) { // Paper - fix wrong block state
        """);
    }
}
