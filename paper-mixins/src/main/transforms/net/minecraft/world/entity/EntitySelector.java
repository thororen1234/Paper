package io.papermc.paper.transforms.net.minecraft.world.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntitySelector implements SourceMixin {

    @Override
    public void apply(final Source source) {
        if (source.version().equals("26.3")) {
            source.insert("after EntitySelector/CAN_BE_PICKED", """
                // Paper start - Ability to control player's insomnia and phantoms
                public static Predicate<Player> IS_INSOMNIAC = (player) -> {
                    int playerInsomniaTicks = player.level().paperConfig().entities.behavior.playerInsomniaStartTicks;
                    if (playerInsomniaTicks <= 0) {
                        return false;
                    }

                    net.minecraft.server.level.ServerPlayer serverPlayer = (net.minecraft.server.level.ServerPlayer) player;
                    return net.minecraft.util.Mth.clamp(serverPlayer.getStats().getValue(net.minecraft.stats.Stats.CUSTOM.get(net.minecraft.stats.Stats.TIME_SINCE_REST)), 1, Integer.MAX_VALUE) >= playerInsomniaTicks;
                };
                // Paper end - Ability to control player's insomnia and phantoms
                // Paper start - Affects Spawning API
                public static final Predicate<Entity> PLAYER_AFFECTS_SPAWNING = (entity) -> {
                    return !entity.isSpectator() && entity.isAlive() && entity instanceof Player player && player.affectsSpawning;
                };
                // Paper end - Affects Spawning API
            """);
        } else {
            source.insert("after EntitySelector/CAN_BE_PICKED", """
                // Paper start - Ability to control player's insomnia and phantoms
                public static Predicate<Player> IS_INSOMNIAC = (player) -> {
                    int playerInsomniaTicks = player.level().paperConfig().entities.behavior.playerInsomniaStartTicks;
                    if (playerInsomniaTicks <= 0) {
                        return false;
                    }

                    net.minecraft.server.level.ServerPlayer serverPlayer = (net.minecraft.server.level.ServerPlayer) player;
                    return Math.clamp(serverPlayer.getStats().getValue(net.minecraft.stats.Stats.CUSTOM.get(net.minecraft.stats.Stats.TIME_SINCE_REST)), 1, Integer.MAX_VALUE) >= playerInsomniaTicks;
                };
                // Paper end - Ability to control player's insomnia and phantoms
                // Paper start - Affects Spawning API
                public static final Predicate<Entity> PLAYER_AFFECTS_SPAWNING = (entity) -> {
                    return !entity.isSpectator() && entity.isAlive() && entity instanceof Player player && player.affectsSpawning;
                };
                // Paper end - Affects Spawning API
            """);
        }
        source.replace("EntitySelector/pushableBy(Entity)/call isPushable", """
                            if (!input.isPushable() || !input.canCollideWithBukkit(entity) || !entity.canCollideWithBukkit(input)) { // CraftBukkit - collidable API // Paper - Climbing should not bypass cramming gamerule
        """);
        source.replace("EntitySelector/pushableBy(Entity)/equal_to [4/4]", """
                                if (theirCollisionRule == Team.CollisionRule.NEVER || (input instanceof Player && !io.papermc.paper.configuration.GlobalConfiguration.get().collisions.enablePlayerCollisions)) { // Paper - Configurable player collision
        """);
    }
}
