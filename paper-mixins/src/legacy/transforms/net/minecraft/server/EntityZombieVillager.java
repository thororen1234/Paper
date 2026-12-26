package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityZombieVillager implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after use javax", """
        // CraftBukkit start
        import org.bukkit.craftbukkit.event.CraftEventFactory;
        import org.bukkit.entity.ZombieVillager;
        import org.bukkit.event.entity.EntityTransformEvent;
        // CraftBukkit end
        """);
        source.insert(
            //? if >= 1.15.2 {
            "after EntityZombieVillager/bA",
            //?} else {
            /*"after EntityZombieVillager/bD",
            *///?}
            """
            private int lastTick = MinecraftServer.currentTick; // CraftBukkit - add field
        """);
        source.insert("after EntityZombieVillager/tick()/i",
        //? if >= 1.15.2 {
            """
                    // CraftBukkit start - Use wall time instead of ticks for villager conversion
                    int elapsedTicks = MinecraftServer.currentTick - this.lastTick;
                    i *= elapsedTicks;
                    // CraftBukkit end
        """);
        source.insert("tail EntityZombieVillager/tick()", """
                this.lastTick = MinecraftServer.currentTick; // CraftBukkit
        """);
        //?} else {
        /*    """
                    // CraftBukkit start - Use wall time instead of ticks for villager conversion
                    int elapsedTicks = MinecraftServer.currentTick - this.lastTick;
                    this.lastTick = MinecraftServer.currentTick;
                    i *= elapsedTicks;
                    // CraftBukkit end
        """);
        *///?}
        source.replace("after EntityZombieVillager/startConversion(UUID, int)/call set", "after EntityZombieVillager/startConversion(UUID, int)/minus", """
                // CraftBukkit start
                this.persistent = true; // CraftBukkit - SPIGOT-4684 update persistence
                this.removeEffect(MobEffects.WEAKNESS, org.bukkit.event.entity.EntityPotionEffectEvent.Cause.CONVERSION);
                this.addEffect(new MobEffect(MobEffects.INCREASE_DAMAGE, i, Math.min(this.world.getDifficulty().a() - 1, 0)), org.bukkit.event.entity.EntityPotionEffectEvent.Cause.CONVERSION);
                // CraftBukkit end
        """);
        source.replace("EntityZombieVillager/a(WorldServer)/call die", """
                // this.die(); // CraftBukkit - moved down
        """);
        source.replace("EntityZombieVillager/a(WorldServer)/call addEntity", """
                // CraftBukkit start
                if (CraftEventFactory.callEntityTransformEvent(this, entityvillager, EntityTransformEvent.TransformReason.CURED).isCancelled()) {
                    ((ZombieVillager) getBukkitEntity()).setConversionTime(-1); // SPIGOT-5208: End conversion to stop event spam
                    return;
                }
                if (!new com.destroystokyo.paper.event.entity.EntityTransformedEvent(this.getBukkitEntity(), entityvillager.getBukkitEntity(), com.destroystokyo.paper.event.entity.EntityTransformedEvent.TransformedReason.CURED).callEvent()) return; // Paper
                this.die(); // CraftBukkit - from above
                worldserver.addEntity(entityvillager, org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason.CURED); // CraftBukkit - add SpawnReason
                // CraftBukkit end
        """);
        source.replace("EntityZombieVillager/a(WorldServer)/new MobEffect", """
                entityvillager.addEffect(new MobEffect(MobEffects.CONFUSION, 200, 0), org.bukkit.event.entity.EntityPotionEffectEvent.Cause.CONVERSION); // CraftBukkit
        """);
    }
}
