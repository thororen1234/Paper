package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityZombieVillager implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use javax", """
        // CraftBukkit start
        import org.bukkit.craftbukkit.event.CraftEventFactory;
        import org.bukkit.event.entity.EntityTransformEvent;
        // CraftBukkit end
        """);
        source.insert("after EntityZombieVillager/bD", """
            private int lastTick = MinecraftServer.currentTick; // CraftBukkit - add field
        """);
        source.replace("head EntityZombieVillager/tick()", "before EntityZombieVillager/tick()/i", """
                if (!this.world.isClientSide && this.isConverting() && this.isAlive()) { // CraftBukkit
        """);
        source.insert("after EntityZombieVillager/tick()/i", """
                    // CraftBukkit start - Use wall time instead of ticks for villager conversion
                    int elapsedTicks = MinecraftServer.currentTick - this.lastTick;
                    this.lastTick = MinecraftServer.currentTick;
                    i *= elapsedTicks;
                    // CraftBukkit end
        """);
        source.replace("after EntityZombieVillager/startConversion(UUID, int)/call set", "after EntityZombieVillager/startConversion(UUID, int)/minus", """
                // CraftBukkit start
                this.persistent = true; // CraftBukkit - SPIGOT-4684 update persistence
                this.removeEffect(MobEffects.WEAKNESS, org.bukkit.event.entity.EntityPotionEffectEvent.Cause.CONVERSION);
                this.addEffect(new MobEffect(MobEffects.INCREASE_DAMAGE, i, Math.min(this.world.getDifficulty().a() - 1, 0)), org.bukkit.event.entity.EntityPotionEffectEvent.Cause.CONVERSION);
                // CraftBukkit end
        """);
        source.replace("head EntityZombieVillager/dJ()", "after EntityZombieVillager/dJ()/entityvillager", """
                EntityVillager entityvillager = EntityTypes.VILLAGER.create(world); // Paper
        """);
        source.replace("EntityZombieVillager/dJ()/call kill", """
                // this.world.kill(this); // CraftBukkit - moved down
        """);
        source.replace("before EntityZombieVillager/dJ()/call addEntity", "before EntityZombieVillager/dJ()/not_equal_to", """
                // CraftBukkit start
                if (CraftEventFactory.callEntityTransformEvent(this, entityvillager, EntityTransformEvent.TransformReason.CURED).isCancelled()) {
                    return;
                }
                if (!new com.destroystokyo.paper.event.entity.EntityTransformedEvent(this.getBukkitEntity(), entityvillager.getBukkitEntity(), com.destroystokyo.paper.event.entity.EntityTransformedEvent.TransformedReason.CURED).callEvent()) return; // Paper
                this.world.kill(this); // CraftBukkit - from above
                this.world.addEntity(entityvillager, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.CURED); // CraftBukkit - add SpawnReason
                // CraftBukkit end
        """);
        source.replace("EntityZombieVillager/dJ()/new MobEffect", """
                entityvillager.addEffect(new MobEffect(MobEffects.CONFUSION, 200, 0), org.bukkit.event.entity.EntityPotionEffectEvent.Cause.CONVERSION); // CraftBukkit
        """);
    }
}
