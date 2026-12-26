package io.papermc.paper.transforms.net.minecraft.world.entity.projectile.throwableitemprojectile;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class AbstractThrownPotion implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before AbstractThrownPotion/onHitBlock(BlockHitResult)", "after AbstractThrownPotion/onHitBlock(BlockHitResult)/call onHitBlock", """
            protected void extinguishFires(final BlockHitResult hitResult) { // Paper - move after PotionSplashEvent call to prevent putting out fires for cancelled events
        """);
        source.insert("before AbstractThrownPotion/onHit(HitResult)/call level", """
                // Paper start - More projectile API
                this.splash(hitResult);
            }

            public void splash(final @org.jspecify.annotations.Nullable HitResult hitResult) { // Paper
                // Paper end - More projectile API
        """);
        source.replace("before AbstractThrownPotion/onHit(HitResult)/call affectEntitiesAround", "after AbstractThrownPotion/onHit(HitResult)/call onHitAsPotion", """
                    boolean showEffects = this.affectEntitiesAround(level, potion, hitResult); // Paper - pass HitResult / Fix potions splash events
                    if (true || potion.hasEffects()) { // CraftBukkit - Call event even if no effects to apply
                        showEffects |= this.onHitAsPotion(level, potionItemStack, hitResult); // Paper - pass HitResult
        """);
        source.insert("before AbstractThrownPotion/onHit(HitResult)/call get", "            if (showEffects) { // Paper - Fix potions splash events\n");
        source.insert("after AbstractThrownPotion/onHit(HitResult)/if [3/5]", "            } // Paper - Fix potions splash events\n");
        source.replace("AbstractThrownPotion/onHit(HitResult)/call discard", """
                    this.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.HIT); // CraftBukkit - add Bukkit remove cause
        """);
        source.replace("AbstractThrownPotion/affectEntitiesAround(ServerLevel, PotionContents)/level", """
            private static final Predicate<LivingEntity> APPLY_WATER_GET_ENTITIES_PREDICATE = AbstractThrownPotion.WATER_SENSITIVE_OR_ON_FIRE.or(Axolotl.class::isInstance); // Paper - Fix potions splash events

            private boolean affectEntitiesAround(final ServerLevel level, final PotionContents potion, final @org.jspecify.annotations.Nullable HitResult hitResult) { // Paper - PotionSplashEvents
        """);
        source.replace("before AbstractThrownPotion/affectEntitiesAround(ServerLevel, PotionContents)/conditional_or", "after AbstractThrownPotion/affectEntitiesAround(ServerLevel, PotionContents)/entity", """
                // Paper start - Fix potions splash events
                java.util.Map<org.bukkit.entity.LivingEntity, Double> affected = new java.util.HashMap<>();
                java.util.Set<org.bukkit.entity.LivingEntity> rehydrate = new java.util.HashSet<>();
                java.util.Set<org.bukkit.entity.LivingEntity> extinguish = new java.util.HashSet<>();
                // Paper end - Fix potions splash events
                // Paper start - only compute entities once
                final boolean rehydratesAxolotls = potion.is(PotionTags.REHYDRATES_AXOLOTLS);
                if (hurtsWaterSensitiveEntities || extinguishesEntities || rehydratesAxolotls) {
                    for (LivingEntity entity : this.level().getEntitiesOfClass(LivingEntity.class, aabb, APPLY_WATER_GET_ENTITIES_PREDICATE)) {
                        if (rehydratesAxolotls && entity instanceof final Axolotl axolot) {
                            rehydrate.add(axolot.getBukkitEntity()); // Paper - PotionSplashEvents
                        }
                        // Paper end - only compute entities once
        """);
        source.replace("AbstractThrownPotion/affectEntitiesAround(ServerLevel, PotionContents)/call getOwner", """
                                affected.put(entity.getBukkitEntity(), 1.0); // Paper - PotionSplashEvents
        """);
        source.replace("AbstractThrownPotion/affectEntitiesAround(ServerLevel, PotionContents)/call extinguishFire", """
                                extinguish.add(entity.getBukkitEntity()); // Paper - PotionSplashEvents
        """);
        source.replace("before AbstractThrownPotion/affectEntitiesAround(ServerLevel, PotionContents)/access REHYDRATES_AXOLOTLS", "after AbstractThrownPotion/affectEntitiesAround(ServerLevel, PotionContents)/call rehydrate", """
                // Paper - only compute entities once - move up
                // Paper start - Fix potions splash events
                io.papermc.paper.event.entity.WaterBottleSplashEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callWaterBottleSplashEvent(
                    this, hitResult, affected, rehydrate, extinguish
                );
                if (!event.isCancelled()) {
                    if (hitResult != null && hitResult.getType() == HitResult.Type.BLOCK) {
                        this.extinguishFires((BlockHitResult) hitResult);
                    }

                    for (org.bukkit.entity.LivingEntity affectedEntity : event.getToDamage()) {
                        ((org.bukkit.craftbukkit.entity.CraftLivingEntity) affectedEntity).getHandle().hurtServer(level, this.damageSources().indirectMagic(this, this.getOwner()), 1.0F);
                    }
                    for (org.bukkit.entity.LivingEntity toExtinguish : event.getToExtinguish()) {
                        ((org.bukkit.craftbukkit.entity.CraftLivingEntity) toExtinguish).getHandle().extinguishFire();
                    }
                    for (org.bukkit.entity.LivingEntity toRehydrate : event.getToRehydrate()) {
                        if (((org.bukkit.craftbukkit.entity.CraftLivingEntity) toRehydrate).getHandle() instanceof Axolotl axolotl) {
                            axolotl.rehydrate();
                        }
        """);
        source.insert("tail AbstractThrownPotion/affectEntitiesAround(ServerLevel, PotionContents)", """
                return !event.isCancelled();
                // Paper end - Fix potions splash events
        """);
        source.replace("AbstractThrownPotion/onHitAsPotion(ServerLevel, ItemStack, HitResult)", """
            protected abstract boolean onHitAsPotion(ServerLevel level, ItemStack potionItem, @org.jspecify.annotations.Nullable HitResult hitResult); // Paper - Fix potions splash events & More Projectile API
        """);
        source.insert("before AbstractThrownPotion/douseFire(BlockPos)/call destroyBlock", """
                    if (org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(this, pos, blockState.getFluidState().createLegacyBlock())) { // Paper - fix wrong block state
        """);
        source.insert("before AbstractThrownPotion/douseFire(BlockPos)/call isLit", "            } // CraftBukkit\n");
        source.insert("before AbstractThrownPotion/douseFire(BlockPos)/call extinguish", """
                    if (org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(this, pos, blockState.setValue(AbstractCandleBlock.LIT, false))) { // CraftBukkit
        """);
        source.insert("before AbstractThrownPotion/douseFire(BlockPos)/call isLitCampfire", "            } // CraftBukkit\n");
        source.insert("before AbstractThrownPotion/douseFire(BlockPos)/call levelEvent", """
                    if (org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(this, pos, blockState.setValue(CampfireBlock.LIT, false))) { // CraftBukkit
        """);
        source.insert("after AbstractThrownPotion/douseFire(BlockPos)/call setValue", "            } // CraftBukkit\n");
    }
}
