package io.papermc.paper.transforms.net.minecraft.world.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntitySelector implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert(
            //? if >= 1.18.2 {
            "after EntitySelector/call and",
            //?} else {
            /*"after EntitySelector/NO_SPECTATORS",
            *///?}
            """
            public static Predicate<Player> isInsomniac = (player) -> net.minecraft.util.Mth.clamp(((net.minecraft.server.level.ServerPlayer) player).getStats().getValue(net.minecraft.stats.Stats.CUSTOM.get(net.minecraft.stats.Stats.TIME_SINCE_REST)), 1, Integer.MAX_VALUE) >= 72000; // Paper
        """);
        source.insert("head EntitySelector/<init>()", """
            // Paper start
            public static final Predicate<Entity> affectsSpawning = (entity) -> {
                return !entity.isSpectator() && entity.isAlive() && (entity instanceof net.minecraft.server.level.ServerPlayer) && ((net.minecraft.server.level.ServerPlayer) entity).affectsSpawning;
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
