package io.papermc.paper.transforms.net.minecraft.world.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntitySelector implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after EntitySelector/CAN_BE_PICKED", """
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
        source.replace("before EntitySelector/pushableBy(Entity)/pushedEntity", "after EntitySelector/pushableBy(Entity)/call isPushable", """
                    pushedEntity -> {
                        if (!pushedEntity.isCollidable(ignoreClimbing) || !pushedEntity.canCollideWithBukkit(entity) || !entity.canCollideWithBukkit(pushedEntity)) { // CraftBukkit - collidable API // Paper - Climbing should not bypass cramming gamerule
                            return false;
                        } else if (!entity.level().isClientSide || pushedEntity instanceof Player && ((Player)pushedEntity).isLocalPlayer()) {
                            Team team1 = pushedEntity.getTeam();
                            Team.CollisionRule collisionRule1 = team1 == null ? Team.CollisionRule.ALWAYS : team1.getCollisionRule();
                            if (collisionRule1 == Team.CollisionRule.NEVER || (pushedEntity instanceof Player && !io.papermc.paper.configuration.GlobalConfiguration.get().collisions.enablePlayerCollisions)) { // Paper - Configurable player collision
        """);
        source.replace("before EntitySelector/pushableBy(Entity)/call level", "after EntitySelector/pushableBy(Entity)/if [2/2]", "");
        source.replace("head EntitySelector/pushableBy(Entity)/block [7/7]", "tail EntitySelector/pushableBy(Entity)/block [7/7]", """
                                boolean flag = team != null && team.isAlliedTo(team1);
                                return (collisionRule != Team.CollisionRule.PUSH_OWN_TEAM && collisionRule1 != Team.CollisionRule.PUSH_OWN_TEAM || !flag)
                                    && (collisionRule != Team.CollisionRule.PUSH_OTHER_TEAMS && collisionRule1 != Team.CollisionRule.PUSH_OTHER_TEAMS || flag);
        """);
        source.insert("tail EntitySelector/pushableBy(Entity)/block [2/7]", """
                        } else {
                            return false;
        """);
        source.replace("after EntitySelector/pushableBy(Entity)/lambda_expression", "tail EntitySelector/pushableBy(Entity)", """
                    }
                ));
        """);
    }
}
