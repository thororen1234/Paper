package io.papermc.paper.transforms.net.minecraft.world.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Leashable implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("Leashable/readLeashDataInternal(CompoundTag)/call left", """
                    // Paper start
                    final CompoundTag leashTag = tag.getCompound("leash");
                    if (!leashTag.hasUUID("UUID")) {
                        return null;
                    }
                    return new Leashable.LeashData(Either.left(leashTag.getUUID("UUID")));
                    // Paper end
        """);
        source.insert("before Leashable/writeLeashData(CompoundTag, Leashable.LeashData)/instance_of", """
                    // CraftBukkit start - SPIGOT-7487: Don't save (and possible drop) leash, when the holder was removed by a plugin
                    if (leashData.leashHolder != null && leashData.leashHolder.pluginRemoved) {
                        return;
                    }
                    // CraftBukkit end
        """);
        source.insert("before Leashable/restoreLeashFromSave(E, Leashable.LeashData)/use Items", """
                        entity.forceDrops = true; // CraftBukkit
        """);
        source.insert("before Leashable/restoreLeashFromSave(E, Leashable.LeashData)/call setLeashData", """
                        entity.forceDrops = false; // CraftBukkit
        """);
        source.insert("before Leashable/dropLeash(E, boolean, boolean)/use Items", """
                            entity.forceDrops = true; // CraftBukkit
        """);
        source.insert("after Leashable/dropLeash(E, boolean, boolean)/use Items", """
                            entity.forceDrops = false; // CraftBukkit
        """);
        source.replace("Leashable/tickLeash(ServerLevel, E)/use level", """
                        // Paper start - Expand EntityUnleashEvent
                        final org.bukkit.event.entity.EntityUnleashEvent event = new org.bukkit.event.entity.EntityUnleashEvent(
                            entity.getBukkitEntity(),
                            !entity.isAlive() ? org.bukkit.event.entity.EntityUnleashEvent.UnleashReason.PLAYER_UNLEASH : org.bukkit.event.entity.EntityUnleashEvent.UnleashReason.HOLDER_GONE,
                            level.getGameRules().getBoolean(GameRules.RULE_DOENTITYDROPS) && !entity.pluginRemoved
                        );
                        event.callEvent();
                        if (event.isDropLeash()) { // CraftBukkit - SPIGOT-7487: Don't drop leash, when the holder was removed by a plugin
                            // Paper end - Expand EntityUnleashEvent
        """);
        source.replace("before Leashable/tickLeash(ServerLevel, E)/if [7/8]", "before Leashable/tickLeash(ServerLevel, E)/call leashTooFarBehaviour", """
                        if (f > entity.level().paperConfig().misc.maxLeashDistance.or(LEASH_TOO_FAR_DIST)) { // Paper - Configurable max leash distance
        """);
        source.replace("head Leashable/leashTooFarBehaviour()", "tail Leashable/leashTooFarBehaviour()", """
                // CraftBukkit start
                boolean dropLeash = true; // Paper
                if (this instanceof Entity entity) {
                    // Paper start - Expand EntityUnleashEvent
                    final org.bukkit.event.entity.EntityUnleashEvent event = new org.bukkit.event.entity.EntityUnleashEvent(entity.getBukkitEntity(), org.bukkit.event.entity.EntityUnleashEvent.UnleashReason.DISTANCE, true);
                    if (!event.callEvent()) return;
                    dropLeash = event.isDropLeash();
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
