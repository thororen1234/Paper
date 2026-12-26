package io.papermc.paper.transforms.net.minecraft.world.entity.monster;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Creeper implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after Creeper/droppedSkulls", "    public @Nullable Entity entityIgniter; // CraftBukkit\n");
        source.replace("Creeper/readAdditionalSaveData(ValueInput)/call ignite", """
                    this.entityData.set(DATA_IS_IGNITED, true); // Paper - set directly to avoid firing event
        """);
        source.replace("Creeper/setTarget(LivingEntity)/target", """
            public boolean setTarget(final @Nullable LivingEntity target, org.bukkit.event.entity.EntityTargetEvent.@Nullable TargetReason reason) { // CraftBukkit
        """);
        source.replace("Creeper/setTarget(LivingEntity)/call setTarget", "            return super.setTarget(target, reason); // CraftBukkit\n");
        source.insert("after Creeper/setTarget(LivingEntity)/if", "        return false; // CraftBukkit\n");
        source.replace("Creeper/killedEntity(ServerLevel, LivingEntity, DamageSource)/level", """
            public boolean killedEntityPreEvent(final ServerLevel level, final LivingEntity entity, final DamageSource source) { // Paper
        """);
        if (source.version().equals("26.3")) {
            source.replace("Creeper/killedEntity(ServerLevel, LivingEntity, DamageSource)/assignment", """
                            entity.postDeathEventTasks.add(() -> this.droppedSkulls = true); // Paper
            """);
        } else {
            source.replace("Creeper/killedEntity(ServerLevel, LivingEntity, DamageSource)/call spawnAtLocation", """
                            if (entity.spawnAtLocation(level, itemStack, net.minecraft.world.phys.Vec3.ZERO, drop -> this.droppedSkulls = true) != null) { // Paper - captured death drops only spawn after the death event
            """);
        }
        source.replace("Creeper/killedEntity(ServerLevel, LivingEntity, DamageSource)/call killedEntity", """
                return super.killedEntityPreEvent(level, entity, source); // Paper
        """);
        source.insert("before Creeper/thunderHit(ServerLevel, LightningBolt)/call set", """
                // CraftBukkit start
                if (org.bukkit.craftbukkit.event.CraftEventFactory.callCreeperPowerEvent(this, lightningBolt, org.bukkit.event.entity.CreeperPowerEvent.PowerCause.LIGHTNING).isCancelled()) {
                    return;
                }
                // CraftBukkit end
        """);
        source.insert("before Creeper/mobInteract(Player, InteractionHand)", """
            // CraftBukkit start
            public void setPowered(boolean powered) {
                this.entityData.set(DATA_IS_POWERED, powered);
            }
            // CraftBukkit end

        """);
        source.insert("before Creeper/mobInteract(Player, InteractionHand)/call ignite", "                this.entityIgniter = player; // CraftBukkit\n");
        source.replace("Creeper/mobInteract(Player, InteractionHand)/call isDamageableItem", """
                        if (itemStack.getMaxDamage() == 0) { // CraftBukkit - fix MC-264285: unbreakable flint and steels are completely consumed when igniting a creeper
        """);
        source.insert("before Creeper/explodeCreeper()/access dead", """
                    // CraftBukkit start
                    org.bukkit.event.entity.ExplosionPrimeEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callExplosionPrimeEvent(this, this.explosionRadius * explosionMultiplier, false);
                    if (!event.isCancelled()) {
                    // CraftBukkit end
        """);
        source.replace("Creeper/explodeCreeper()/call getX", """
                    level.explode(this, this.getX(), this.getY(), this.getZ(), event.getRadius(), event.getFire(), Level.ExplosionInteraction.MOB); // CraftBukkit // Paper - fix DamageSource API (revert to vanilla, no, just no, don't change this)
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
        source.replace("Creeper/spawnLingeringCloud()/call isEmpty", """
                if (!activeEffects.isEmpty() && !this.level().paperConfig().entities.behavior.disableCreeperLingeringEffect) { // Paper - Option to disable creeper lingering effect
        """);
        source.insert("before Creeper/spawnLingeringCloud()/call setRadius", "            cloud.setOwner(this); // CraftBukkit\n");
        source.replace("Creeper/spawnLingeringCloud()/call addFreshEntity", """
                    this.level().addFreshEntity(cloud, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.EXPLOSION); // CraftBukkit
                }
            }

            // Paper start - Call CreeperIgniteEvent
            public void setIgnited(boolean ignited) {
                if (isIgnited() != ignited) {
                    com.destroystokyo.paper.event.entity.CreeperIgniteEvent event = new com.destroystokyo.paper.event.entity.CreeperIgniteEvent((org.bukkit.entity.Creeper) getBukkitEntity(), ignited);
                    if (event.callEvent()) {
                        this.entityData.set(DATA_IS_IGNITED, event.isIgnited());
                    }
        """);
        source.insert("after Creeper/spawnLingeringCloud()", "    // Paper end - Call CreeperIgniteEvent\n");
        source.replace("Creeper/ignite()/call set", "        setIgnited(true); // Paper - Call CreeperIgniteEvent\n");
    }
}
