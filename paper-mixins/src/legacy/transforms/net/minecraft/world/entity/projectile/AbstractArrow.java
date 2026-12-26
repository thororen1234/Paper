package io.papermc.paper.transforms.net.minecraft.world.entity.projectile;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class AbstractArrow implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert(
            //? if >= 1.21.3 {
            "head AbstractArrow/tick()/block [13/21]",
            //?} else {
            /*"after AbstractArrow/tick()/block [9/27]",
            *///?}
            """
                    if (tickCount > 200) this.tickDespawn(); // Paper - tick despawnCounter regardless after 10 seconds
        """);
        source.insert("before AbstractArrow/getDefaultGravity()", """
            // Paper start - Fix cancelling ProjectileHitEvent for piercing arrows
            @Override
            public ProjectileDeflection preHitTargetOrDeflectSelf(HitResult hitResult) {
                if (hitResult instanceof EntityHitResult entityHitResult && this.hitCancelled && this.getPierceLevel() > 0) {
                    if (this.piercingIgnoreEntityIds == null) {
                        this.piercingIgnoreEntityIds = new IntOpenHashSet(5);
                    }
                    this.piercingIgnoreEntityIds.add(entityHitResult.getEntity().getId());
                }
                return super.preHitTargetOrDeflectSelf(hitResult);
            }
            // Paper end - Fix cancelling ProjectileHitEvent for piercing arrows

        """);
        source.replace("before AbstractArrow/tickDespawn()/if", "after AbstractArrow/tickDespawn()/call level", """
                if (this.life >= (pickup == Pickup.CREATIVE_ONLY ? this.level().paperConfig().entities.spawning.creativeArrowDespawnRate.value() : (pickup == Pickup.DISALLOWED ? this.level().paperConfig().entities.spawning.nonPlayerArrowDespawnRate.value() : ((this instanceof ThrownTrident) ? this.level().spigotConfig.tridentDespawnRate : this.level().spigotConfig.arrowDespawnRate)))) { // Spigot // Paper - Configurable non-player arrow despawn rate; TODO: Extract this to init?
        """);
        source.insert("before AbstractArrow/onHitEntity(EntityHitResult)/flag", """
                if (this.isCritArrow()) damagesource = damagesource.critical(); // Paper - add critical damage API
        """);
        source.replace(
            //? if >= 1.21.3 {
            "AbstractArrow/doKnockback(LivingEntity, DamageSource)/access x",
            //?} else {
            /*"AbstractArrow/doKnockback(LivingEntity, DamageSource)/call push",
            *///?}
            """
                        target.push(vec3d.x, 0.1D, vec3d.z, this); // Paper - Add EntityKnockbackByEntityEvent and EntityPushedByEntityAttackEvent
        """);
        source.replace("AbstractArrow/readAdditionalSaveData(CompoundTag)/call getString", """
                    this.soundEvent = (SoundEvent) BuiltInRegistries.SOUND_EVENT.getOptional(ResourceLocation.tryParse(nbt.getString("SoundEvent"))).orElse(this.getDefaultHitGroundSoundEvent()); // Paper - Validate resource location
        """);
        source.insert(
            //? if >= 1.21.3 {
            "before AbstractArrow/setOwner(Entity)/use super",
            //?} else {
            /*"after AbstractArrow/setOwner(Entity)/entity",
            *///?}
            """
                // Paper start - Fix PickupStatus getting reset
                this.setOwner(entity, true);
            }

            public void setOwner(@Nullable Entity entity, boolean resetPickup) {
                // Paper end - Fix PickupStatus getting reset
        """);
        source.insert("before AbstractArrow/setOwner(Entity)/entity1", """
                if (!resetPickup) return; // Paper - Fix PickupStatus getting reset
        """);
    }
}
