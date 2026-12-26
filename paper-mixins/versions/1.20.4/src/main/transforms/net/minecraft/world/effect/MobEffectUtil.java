package io.papermc.paper.transforms.net.minecraft.world.effect;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class MobEffectUtil implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("head MobEffectUtil/addEffectToPlayersAround(ServerLevel, Entity, Vec3, double, MobEffectInstance, int, org.bukkit.event.entity.EntityPotionEffectEvent.Cause)", """
                // Paper start - Add ElderGuardianAppearanceEvent
                return addEffectToPlayersAround(worldserver, entity, vec3d, d0, mobeffect, i, cause, null);
            }

            public static List<ServerPlayer> addEffectToPlayersAround(ServerLevel worldserver, @Nullable Entity entity, Vec3 vec3d, double d0, MobEffectInstance mobeffect, int i, org.bukkit.event.entity.EntityPotionEffectEvent.Cause cause, @Nullable java.util.function.Predicate<ServerPlayer> playerPredicate) {
                // Paper end - Add ElderGuardianAppearanceEvent
        """);
        source.replace("MobEffectUtil/addEffectToPlayersAround(ServerLevel, Entity, Vec3, double, MobEffectInstance, int, org.bukkit.event.entity.EntityPotionEffectEvent.Cause)/minus", """
                    // Paper start - Add ElderGuardianAppearanceEvent
                    boolean condition = entityplayer.gameMode.isSurvival() && (entity == null || !entity.isAlliedTo((Entity) entityplayer)) && vec3d.closerThan(entityplayer.position(), d0) && (!entityplayer.hasEffect(mobeffectlist) || entityplayer.getEffect(mobeffectlist).getAmplifier() < mobeffect.getAmplifier() || entityplayer.getEffect(mobeffectlist).endsWithin(i - 1));
                    if (condition) {
                        return playerPredicate == null || playerPredicate.test(entityplayer); // Only test the player AFTER it is true
                    } else {
                        return false;
                    }
                    // Paper ned - Add ElderGuardianAppearanceEvent
        """);
    }
}
