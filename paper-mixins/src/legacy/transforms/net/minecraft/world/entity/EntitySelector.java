package io.papermc.paper.transforms.net.minecraft.world.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntitySelector implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert(
            //? if >= 1.21.3 {
            "after EntitySelector/CAN_BE_PICKED",
            //?} else {
            /*"after EntitySelector/call and",
            *///?}
            """
            // Paper start - Ability to control player's insomnia and phantoms
            public static Predicate<Player> IS_INSOMNIAC = (player) -> {
                net.minecraft.server.level.ServerPlayer serverPlayer = (net.minecraft.server.level.ServerPlayer) player;
                int playerInsomniaTicks = serverPlayer.level().paperConfig().entities.behavior.playerInsomniaStartTicks;

                if (playerInsomniaTicks <= 0) {
                    return false;
                }

                return net.minecraft.util.Mth.clamp(serverPlayer.getStats().getValue(net.minecraft.stats.Stats.CUSTOM.get(net.minecraft.stats.Stats.TIME_SINCE_REST)), 1, Integer.MAX_VALUE) >= playerInsomniaTicks;
            };
            // Paper end - Ability to control player's insomnia and phantoms
        """);
        source.insert("head EntitySelector/<init>()", """
            // Paper start - Affects Spawning API
            public static final Predicate<Entity> PLAYER_AFFECTS_SPAWNING = (entity) -> {
                return !entity.isSpectator() && entity.isAlive() && entity instanceof Player player && player.affectsSpawning;
            };
            // Paper end - Affects Spawning API
        """);
        source.insert("head EntitySelector/pushableBy(Entity)", """
                // Paper start - Climbing should not bypass cramming gamerule
                return pushable(entity, false);
            }
            public static Predicate<Entity> pushable(Entity entity, boolean ignoreClimbing) {
                // Paper end - Climbing should not bypass cramming gamerule
        """);
        source.replace(
            //? if >= 1.21.3 {
            "EntitySelector/pushableBy(Entity)/call canCollideWithBukkit",
            //?} else {
            /*"after EntitySelector/pushableBy(Entity)/entity1", "after EntitySelector/pushableBy(Entity)/call canCollideWithBukkit",
            *///?}
            """
                    if (!entity1.isCollidable(ignoreClimbing) || !entity1.canCollideWithBukkit(entity) || !entity.canCollideWithBukkit(entity1)) { // CraftBukkit - collidable API // Paper - Climbing should not bypass cramming gamerule
        """);
        //? if >= 1.21.1 {
        source.replace("EntitySelector/pushableBy(Entity)/call level", """
                    } else if (entity1 instanceof Player && entity instanceof Player && !io.papermc.paper.configuration.GlobalConfiguration.get().collisions.enablePlayerCollisions) { // Paper - Configurable player collision
        """);
        //?}
    }
}
