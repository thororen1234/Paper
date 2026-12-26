package io.papermc.paper.transforms.net.minecraft.world.effect;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class MobEffectUtil implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before MobEffectUtil/addEffectToPlayersAround(ServerLevel, Entity, Vec3, double, MobEffectInstance, int)/effect", """
                // CraftBukkit start
                return MobEffectUtil.addEffectToPlayersAround(level, source, position, radius, effectInstance, displayEffectLimit, org.bukkit.event.entity.EntityPotionEffectEvent.Cause.UNKNOWN);
            }

            public static List<ServerPlayer> addEffectToPlayersAround(
                final ServerLevel level,
                final @Nullable Entity source,
                final Vec3 position,
                final double radius,
                final MobEffectInstance effectInstance,
                final int displayEffectLimit,
                final org.bukkit.event.entity.EntityPotionEffectEvent.Cause cause
            ) {
                // Paper start - Add ElderGuardianAppearanceEvent
                return addEffectToPlayersAround(level, source, position, radius, effectInstance, displayEffectLimit, cause, null);
            }

            public static List<ServerPlayer> addEffectToPlayersAround(
                final ServerLevel level,
                final @Nullable Entity source,
                final Vec3 position,
                final double radius,
                final MobEffectInstance effectInstance,
                final int displayEffectLimit,
                final org.bukkit.event.entity.EntityPotionEffectEvent.Cause cause,
                final java.util.function.@Nullable Predicate<ServerPlayer> playerPredicate
            ) {
                // Paper end - Add ElderGuardianAppearanceEvent
                // CraftBukkit end
        """);
        source.replace("MobEffectUtil/addEffectToPlayersAround(ServerLevel, Entity, Vec3, double, MobEffectInstance, int)/call isSurvival", """
                    // Paper start - Add ElderGuardianAppearanceEvent
                    input -> {
                        final boolean condition = input.gameMode.isSurvival()
        """);
        source.replace("after MobEffectUtil/addEffectToPlayersAround(ServerLevel, Entity, Vec3, double, MobEffectInstance, int)/call endsWithin", "after MobEffectUtil/addEffectToPlayersAround(ServerLevel, Entity, Vec3, double, MobEffectInstance, int)/conditional_and [1/3]", """
                        );
                        if (condition) {
                            return playerPredicate == null || playerPredicate.test(input); // Only test the player AFTER it is true
                        } else {
                            return false;
                        }
                    }
        """);
        source.replace("MobEffectUtil/addEffectToPlayersAround(ServerLevel, Entity, Vec3, double, MobEffectInstance, int)/call forEach", """
                // Paper end - Add ElderGuardianAppearanceEvent
                players.forEach(player -> player.addEffect(new MobEffectInstance(effectInstance), source, cause)); // CraftBukkit
        """);
    }
}
