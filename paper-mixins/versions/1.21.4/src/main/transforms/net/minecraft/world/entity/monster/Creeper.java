package io.papermc.paper.transforms.net.minecraft.world.entity.monster;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Creeper implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after Creeper/droppedSkulls", """
            public Entity entityIgniter; // CraftBukkit
        """);
        source.replace("Creeper/readAdditionalSaveData(CompoundTag)/call ignite", """
                    this.entityData.set(DATA_IS_IGNITED, true); // Paper - set directly to avoid firing event
        """);
        source.insert("before Creeper/thunderHit(ServerLevel, LightningBolt)/call set", """
                // CraftBukkit start
                if (org.bukkit.craftbukkit.event.CraftEventFactory.callCreeperPowerEvent(this, lightning, org.bukkit.event.entity.CreeperPowerEvent.PowerCause.LIGHTNING).isCancelled()) {
                    return;
                }
                // CraftBukkit end
        """);
        source.insert("after Creeper/thunderHit(ServerLevel, LightningBolt)", """
            // CraftBukkit start
            public void setPowered(boolean powered) {
                this.entityData.set(Creeper.DATA_IS_POWERED, powered);
            }
            // CraftBukkit end

        """);
        source.insert("before Creeper/mobInteract(Player, InteractionHand)/call ignite", """
                        this.entityIgniter = player; // CraftBukkit
        """);
        source.replace("Creeper/mobInteract(Player, InteractionHand)/call isDamageableItem", """
                        if (itemInHand.getMaxDamage() == 0) { // CraftBukkit - fix MC-264285: unbreakable flint and steels are completely consumed when igniting a creeper
        """);
        source.insert("before Creeper/explodeCreeper()/assignment", """
                    // CraftBukkit start
                    org.bukkit.event.entity.ExplosionPrimeEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callExplosionPrimeEvent(this, this.explosionRadius * f, false);
                    if (!event.isCancelled()) {
                    // CraftBukkit end
        """);
        source.replace("Creeper/explodeCreeper()/use f", """
                    serverLevel.explode(this, this.getX(), this.getY(), this.getZ(), event.getRadius(), event.getFire(), Level.ExplosionInteraction.MOB); // CraftBukkit // Paper - fix DamageSource API (revert to vanilla, no, just no, don't change this)
        """);
        source.replace("Creeper/explodeCreeper()/call discard", """
                    this.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.EXPLODE); // CraftBukkit - add Bukkit remove cause
                    // CraftBukkit start
                    } else {
                        this.swell = 0;
                        this.entityData.set(DATA_IS_IGNITED, false); // Paper
                    }
                    // CraftBukkit end
        """);
        source.replace("before Creeper/spawnLingeringCloud()/if", "after Creeper/spawnLingeringCloud()/call isEmpty", """
                if (!activeEffects.isEmpty() && !this.level().paperConfig().entities.behavior.disableCreeperLingeringEffect) { // Paper - Option to disable creeper lingering effect
        """);
        source.insert("before Creeper/spawnLingeringCloud()/call setRadius", """
                    areaEffectCloud.setOwner(this); // CraftBukkit
        """);
        source.replace("Creeper/spawnLingeringCloud()/call addFreshEntity", """
                    this.level().addFreshEntity(areaEffectCloud, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.EXPLOSION); // CraftBukkit
                }
            }

            // Paper start - CreeperIgniteEvent
            public void setIgnited(boolean ignited) {
                if (isIgnited() != ignited) {
                    com.destroystokyo.paper.event.entity.CreeperIgniteEvent event = new com.destroystokyo.paper.event.entity.CreeperIgniteEvent((org.bukkit.entity.Creeper) getBukkitEntity(), ignited);
                    if (event.callEvent()) {
                        this.entityData.set(DATA_IS_IGNITED, event.isIgnited());
                    }
        """);
        source.insert("after Creeper/spawnLingeringCloud()", """
            // Paper end - CreeperIgniteEvent
        """);
        source.replace("head Creeper/ignite()", "tail Creeper/ignite()", """
                setIgnited(true); // Paper - CreeperIgniteEvent
        """);
    }
}
