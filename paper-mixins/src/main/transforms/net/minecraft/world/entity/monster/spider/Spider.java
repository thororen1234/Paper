package io.papermc.paper.transforms.net.minecraft.world.entity.monster.spider;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Spider implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("Spider/tick()/call setClimbing", """
                    this.setClimbing(this.horizontalCollision && (this.level().paperConfig().entities.behavior.allowSpiderWorldBorderClimbing || !io.papermc.paper.FeatureHooks.isCollidingWithWorldBorder(this))); // Paper - Add config option for spider worldborder climbing // todo broken since 1.21.11
        """);
        if (source.version().equals("26.3")) {
            source.replace("Spider/canBeAffected(MobEffectInstance)/call is", """
                    return (!newEffect.is(MobEffects.POISON) || !this.level().paperConfig().entities.mobEffects.spidersImmuneToPoisonEffect) && super.canBeAffected(newEffect); // Paper - Add config for mobs immune to default effects
            """);
        }
        source.replace("Spider/finalizeSpawn(ServerLevelAccessor, DifficultyInstance, EntitySpawnReason, SpawnGroupData)/call addEffect", """
                        this.addEffect(new MobEffectInstance(effect, -1), null, org.bukkit.event.entity.EntityPotionEffectEvent.Cause.SPIDER_SPAWN, level instanceof net.minecraft.server.level.ServerLevel); // CraftBukkit
        """);
    }
}
