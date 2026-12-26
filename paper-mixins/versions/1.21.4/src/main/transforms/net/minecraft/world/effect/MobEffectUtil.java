package io.papermc.paper.transforms.net.minecraft.world.effect;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class MobEffectUtil implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("head MobEffectUtil/addEffectToPlayersAround(ServerLevel, Entity, Vec3, double, MobEffectInstance, int)/block", """
                // CraftBukkit start
                return MobEffectUtil.addEffectToPlayersAround(level, source, pos, radius, effect, duration, org.bukkit.event.entity.EntityPotionEffectEvent.Cause.UNKNOWN);
            }

            public static List<ServerPlayer> addEffectToPlayersAround(ServerLevel level, @Nullable Entity source, Vec3 pos, double radius, MobEffectInstance effect, int duration, org.bukkit.event.entity.EntityPotionEffectEvent.Cause cause) {
                // Paper start - Add ElderGuardianAppearanceEvent
                return addEffectToPlayersAround(level, source, pos, radius, effect, duration, cause, null);
            }

            public static List<ServerPlayer> addEffectToPlayersAround(ServerLevel level, @Nullable Entity source, Vec3 pos, double radius, MobEffectInstance effect, int duration, org.bukkit.event.entity.EntityPotionEffectEvent.Cause cause, @Nullable java.util.function.Predicate<ServerPlayer> playerPredicate) {
                // Paper end - Add ElderGuardianAppearanceEvent
                // CraftBukkit end
        """);
        source.replace("MobEffectUtil/addEffectToPlayersAround(ServerLevel, Entity, Vec3, double, MobEffectInstance, int)/access gameMode", """
                    // Paper start - Add ElderGuardianAppearanceEvent
                    serverPlayer -> {
                    final boolean condition = serverPlayer.gameMode.isSurvival()
        """);
        source.replace("before MobEffectUtil/addEffectToPlayersAround(ServerLevel, Entity, Vec3, double, MobEffectInstance, int)/call hasEffect", "after MobEffectUtil/addEffectToPlayersAround(ServerLevel, Entity, Vec3, double, MobEffectInstance, int)/call forEach", """
                        !serverPlayer.hasEffect(effect1)
                            || serverPlayer.getEffect(effect1).getAmplifier() < effect.getAmplifier()
                            || serverPlayer.getEffect(effect1).endsWithin(duration - 1)
                    );
                    if (condition) {
                        return playerPredicate == null || playerPredicate.test(serverPlayer); // Only test the player AFTER it is true
                    } else {
                        return false;
                    }
                });
                // Paper end - Add ElderGuardianAppearanceEvent
                players.forEach(serverPlayer -> serverPlayer.addEffect(new MobEffectInstance(effect), source, cause)); // CraftBukkit
        """);
    }
}
