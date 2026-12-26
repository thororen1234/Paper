package io.papermc.paper.transforms.net.minecraft.world.entity.monster.zombie;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Husk implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("Husk/doHurtTarget(ServerLevel, Entity)/call addEffect", """
                    livingEntity.addEffect(new MobEffectInstance(MobEffects.HUNGER, 140 * (int)difficulty), this, org.bukkit.event.entity.EntityPotionEffectEvent.Cause.ATTACK); // CraftBukkit
        """);
        source.replace("Husk/finalizeSpawn(ServerLevelAccessor, DifficultyInstance, EntitySpawnReason, SpawnGroupData)/call setCanPickUpLoot", """
                    this.setCanPickUpLoot(level.getLevel().paperConfig().entities.behavior.mobsCanAlwaysPickUpLoot.zombies || random.nextFloat() < 0.55F * difficultyModifier); // Paper - Add world settings for mobs picking up loot
        """);
    }
}
