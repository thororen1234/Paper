package io.papermc.paper.transforms.net.minecraft.world.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Leashable implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("Leashable/readLeashData(CompoundTag)/call left", """
                    // Paper start
                    final CompoundTag leashTag = nbt.getCompound("leash");
                    if (!leashTag.hasUUID("UUID")) {
                        return null;
                    }
                    return new Leashable.LeashData(Either.left(leashTag.getUUID("UUID")));
                    // Paper end
        """);
        //? if >= 1.21.3 {
        source.replace("before Leashable/tickLeash(ServerLevel, E)/call callEvent", "after Leashable/tickLeash(ServerLevel, E)/use GameRules", """
                        // Paper start - Expand EntityUnleashEvent
                        final EntityUnleashEvent event = new EntityUnleashEvent(entity.getBukkitEntity(), (!entity.isAlive()) ? UnleashReason.PLAYER_UNLEASH : UnleashReason.HOLDER_GONE, world.getGameRules().getBoolean(GameRules.RULE_DOENTITYDROPS) && !entity.pluginRemoved);
                        event.callEvent();
                        Leashable.dropLeash(entity, true, event.isDropLeash()); // CraftBukkit - SPIGOT-7487: Don't drop leash, when the holder was removed by a plugin
                        // Paper end - Expand EntityUnleashEvent
        """);
        source.replace("before Leashable/tickLeash(ServerLevel, E)/if [6/7]", "before Leashable/tickLeash(ServerLevel, E)/call leashTooFarBehaviour",
        //?} else {
        /*source.replace("after Leashable/tickLeash(E)/conditional_or", "after Leashable/tickLeash(E)/call dropLeash", """
                        // Paper start - Expand EntityUnleashEvent
                        final EntityUnleashEvent event = new EntityUnleashEvent(entity.getBukkitEntity(), (!entity.isAlive()) ? UnleashReason.PLAYER_UNLEASH : UnleashReason.HOLDER_GONE, !entity.pluginRemoved);
                        event.callEvent();
                        Leashable.dropLeash(entity, true, event.isDropLeash()); // CraftBukkit - SPIGOT-7487: Don't drop leash, when the holder was removed by a plugin
                        // Paper end - Expand EntityUnleashEvent
        """);
        source.replace("before Leashable/tickLeash(E)/if [6/7]", "before Leashable/tickLeash(E)/call leashTooFarBehaviour",
        *///?}
            """
                        if ((double) f > entity.level().paperConfig().misc.maxLeashDistance.or(LEASH_TOO_FAR_DIST)) { // Paper - Configurable max leash distance
        """);
        source.insert("before Leashable/leashTooFarBehaviour()/if", """
                boolean dropLeash = true; // Paper
        """);
        source.replace(
            //? if >= 1.21.3 {
            "Leashable/leashTooFarBehaviour()/call level",
            //?} else {
            /*"after Leashable/leashTooFarBehaviour()/entity", "after Leashable/leashTooFarBehaviour()/call level",
            *///?}
            """
                    // Paper start - Expand EntityUnleashEvent
                    final EntityUnleashEvent event = new EntityUnleashEvent(entity.getBukkitEntity(), EntityUnleashEvent.UnleashReason.DISTANCE, true);
                    if (!event.callEvent()) return;
                    dropLeash = event.isDropLeash();
                    // Paper end - Expand EntityUnleashEvent
        """);
        source.replace("before Leashable/leashTooFarBehaviour()/call dropLeash", "tail Leashable/leashTooFarBehaviour()", """
                this.dropLeash(true, dropLeash); // Paper
        """);
    }
}
