package io.papermc.paper.transforms.net.minecraft.world.entity.projectile;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ThrownPotion implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after ThrownPotion/applyWater()/list", """
                Map<LivingEntity, Double> affected = new HashMap<>(); // Paper
        """);
        source.replace("after ThrownPotion/applyWater()/less_than", "after ThrownPotion/applyWater()/call hurt", """
                            // Paper start
                            double intensity = 1.0D - Math.sqrt(d0) / 4.0D;
                            affected.put(entityliving.getBukkitLivingEntity(), intensity);
                            // entityliving.damageEntity(DamageSource.c(entityliving, this.getShooter()), 1.0F); // Paper - moved down
        """);
        source.insert("after ThrownPotion/applyWater()/if [1/2]", """

                org.bukkit.event.entity.PotionSplashEvent event = CraftEventFactory.callPotionSplashEvent(this, affected);
                if (!event.isCancelled()) {
                    for (LivingEntity affectedEntity : event.getAffectedEntities()) {
                        net.minecraft.world.entity.LivingEntity entityliving = ((CraftLivingEntity) affectedEntity).getHandle();
                        entityliving.hurt(DamageSource.indirectMagic(entityliving, this.getOwner()), 1.0F);
                    }
                }
                // Paper end
        """);
        source.insert("before ThrownPotion/applySplash(List<MobEffectInstance>, Entity)/minus", """
                                // Paper - diff on change, used when calling the splash event for water splash potions
        """);
    }
}
