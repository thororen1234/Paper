package io.papermc.paper.transforms.net.minecraft.world.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Leashable implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before Leashable/writeLeashData(ValueOutput, Leashable.@Nullable LeashData)/call storeNullable", """
                // CraftBukkit start - SPIGOT-7487: Don't save (and possible drop) leash, when the holder was removed by a plugin
                if (leashData != null && leashData.leashHolder != null && leashData.leashHolder.pluginRemoved) {
                    return;
                }
                // CraftBukkit end
        """);
        source.replace("Leashable/tickLeash(ServerLevel, E)/call get", """
                        // Paper start - Expand EntityUnleashEvent
                        final org.bukkit.event.entity.EntityUnleashEvent event = new org.bukkit.event.entity.EntityUnleashEvent(
                            entity.getBukkitEntity(),
                            !entity.isAlive() ? org.bukkit.event.entity.EntityUnleashEvent.UnleashReason.LEASHED_GONE : org.bukkit.event.entity.EntityUnleashEvent.UnleashReason.HOLDER_GONE,
                            level.getGameRules().get(GameRules.ENTITY_DROPS) && !entity.pluginRemoved
                        );
                        event.callEvent();
                        if (event.isDropLeash()) { // CraftBukkit - SPIGOT-7487: Don't drop leash, when the holder was removed by a plugin
                            // Paper end - Expand EntityUnleashEvent
        """);
        if (source.version().equals("26.3")) {
            source.replace("before Leashable/tickLeash(ServerLevel, E)/call leashSnapDistance", "after Leashable/tickLeash(ServerLevel, E)/call getX", """
                            if (distanceTo > entity.leashSnapDistanceOrConfig()) { // Paper - Configurable max leash distance
            """);
        } else {
            source.replace("before Leashable/tickLeash(ServerLevel, E)/call leashSnapDistance", "after Leashable/tickLeash(ServerLevel, E)/call getX", """
                            if (distanceTo > entity.leashSnapDistanceOrConfig()) { // Paper - Configurable max leash distance
                                // Paper - moved into net.minecraft.world.entity.Leashable.leashTooFarBehaviour
            """);
        }
        source.insert("before Leashable/leashSnapDistance()", """
            // Paper start - Configurable max leash distance
            default double leashSnapDistanceOrConfig() {
                if (!(this instanceof final Entity entity)) return leashSnapDistance();
                return entity.level().paperConfig().misc.maxLeashDistance.or(leashSnapDistance());
            }
            // Paper end - Configurable max leash distance
        """);
        if (source.version().equals("26.3")) {
            source.replace("Leashable/leashTooFarBehaviour()/call dropLeash", """
                    // CraftBukkit start
                    boolean dropLeash = true; // Paper
                    if (this instanceof Entity entity) {
                        // Paper start - Expand EntityUnleashEvent
                        Entity leashHolder = this.getLeashHolder();
                        Level level = leashHolder.level();

                        final org.bukkit.event.entity.EntityUnleashEvent event = new org.bukkit.event.entity.EntityUnleashEvent(entity.getBukkitEntity(), org.bukkit.event.entity.EntityUnleashEvent.UnleashReason.DISTANCE, true);
                        if (!event.callEvent()) return;

                        dropLeash = event.isDropLeash();
                        level.playSound(null, leashHolder.getX(), leashHolder.getY(), leashHolder.getZ(), SoundEvents.LEAD_BREAK, SoundSource.NEUTRAL, 1.0F, 1.0F); // Moved from Leashable#tickLeash
                    }
                    // CraftBukkit end
                    if (dropLeash) {
                        this.dropLeash();
                    } else {
                        this.removeLeash();
                    }
                    // Paper end - Expand EntityUnleashEvent
            """);
        } else {
            source.replace("Leashable/leashTooFarBehaviour()/call dropLeash", """
                    // CraftBukkit start
                    boolean dropLeash = true; // Paper
                    if (this instanceof Entity entity) {
                        // Paper start - Expand EntityUnleashEvent
                        Entity leashHolder = this.getLeashHolder();
                        Level level = leashHolder.level();

                        final org.bukkit.event.entity.EntityUnleashEvent event = new org.bukkit.event.entity.EntityUnleashEvent(entity.getBukkitEntity(), org.bukkit.event.entity.EntityUnleashEvent.UnleashReason.DISTANCE, true);
                        if (!event.callEvent()) return;

                        dropLeash = event.isDropLeash();
                        level.playSound(null, leashHolder.getX(), leashHolder.getY(), leashHolder.getZ(), SoundEvents.LEAD_BREAK, SoundSource.NEUTRAL); // Moved from Leashable#tickLeash
                    }
                    // CraftBukkit end
                    if (dropLeash) {
                        this.dropLeash();
                    } else {
                        this.removeLeash();
                    }
                    // Paper end - Expand EntityUnleashEvent
            """);
        }
    }
}
