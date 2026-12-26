package io.papermc.paper.transforms.net.minecraft.world.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntitySelector implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after EntitySelector/call and", """
            // Paper start
            public static Predicate<Player> isInsomniac = (player) -> {
                net.minecraft.server.level.ServerPlayer serverPlayer = (net.minecraft.server.level.ServerPlayer) player;
                int playerInsomniaTicks = serverPlayer.getLevel().paperConfig().entities.behavior.playerInsomniaStartTicks;

                if (playerInsomniaTicks <= 0) {
                    return false;
                }

                return net.minecraft.util.Mth.clamp(serverPlayer.getStats().getValue(net.minecraft.stats.Stats.CUSTOM.get(net.minecraft.stats.Stats.TIME_SINCE_REST)), 1, Integer.MAX_VALUE) >= playerInsomniaTicks;
            };
            // Paper end
        """);
        source.insert("head EntitySelector/<init>()", """
            // Paper start
            public static final Predicate<Entity> PLAYER_AFFECTS_SPAWNING = (entity) -> {
                return !entity.isSpectator() && entity.isAlive() && entity instanceof Player player && player.affectsSpawning;
            };
            // Paper end
        """);
        source.insert("head EntitySelector/pushableBy(Entity)", """
                // Paper start - ignoreClimbing param
                return pushable(entity, false);
            }

            public static Predicate<Entity> pushable(Entity entity, boolean ignoreClimbing) {
                // Paper end
        """);
        source.replace("after EntitySelector/pushableBy(Entity)/entity1", "after EntitySelector/pushableBy(Entity)/call canCollideWithBukkit", """
                    if (!entity1.isCollidable(ignoreClimbing) || !entity1.canCollideWithBukkit(entity) || !entity.canCollideWithBukkit(entity1)) { // CraftBukkit - collidable API // Paper - isCollidable
        """);
    }
}
