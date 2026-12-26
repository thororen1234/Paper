package io.papermc.paper.transforms.net.minecraft.world.entity.projectile;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ThrownPotion implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before ThrownPotion/applyWater()", """
            private static final Predicate<net.minecraft.world.entity.LivingEntity> APPLY_WATER_GET_ENTITIES_PREDICATE = ThrownPotion.WATER_SENSITIVE.or(Axolotl.class::isInstance); // Paper
        """);
        source.replace("ThrownPotion/applyWater()/list", """
                List<net.minecraft.world.entity.LivingEntity> list = this.level.getEntitiesOfClass(net.minecraft.world.entity.LivingEntity.class, axisalignedbb, ThrownPotion.APPLY_WATER_GET_ENTITIES_PREDICATE); // Paper
                Map<LivingEntity, Double> affected = new HashMap<>(); // Paper
        """);
        source.insert("before ThrownPotion/applyWater()/d0", """
                        // Paper start - Change into single getEntities for axolotls & water sensitive
                        if (entityliving instanceof Axolotl axolotl) {
                            affected.put(axolotl.getBukkitLivingEntity(), 1.0);
                            continue;
                        }
                        // Paper end
        """);
        source.replace("after ThrownPotion/applyWater()/less_than", "after ThrownPotion/applyWater()/call hurt", """
                            // Paper start
                            double intensity = 1.0D - Math.sqrt(d0) / 4.0D;
                            affected.put(entityliving.getBukkitLivingEntity(), intensity);
                            // entityliving.hurt(DamageSource.indirectMagic(this, this.getOwner()), 1.0F); // Paper - moved down
                            // Paper end
        """);
        source.replace("before ThrownPotion/applyWater()/list1", "after ThrownPotion/applyWater()/call rehydrate", """
                // Paper start
                org.bukkit.event.entity.PotionSplashEvent event = CraftEventFactory.callPotionSplashEvent(this, affected);
                if (!event.isCancelled()) {
                    for (LivingEntity affectedEntity : event.getAffectedEntities()) {
                        net.minecraft.world.entity.LivingEntity entityliving = ((CraftLivingEntity) affectedEntity).getHandle();
                        if (entityliving instanceof Axolotl axolotl && event.getIntensity(affectedEntity) > 0) {
                            axolotl.rehydrate();
                        } else {
                            entityliving.hurt(DamageSource.indirectMagic(this, this.getOwner()), 1.0F);
                        }
                    }
                    // Paper end
        """);
        source.insert("before ThrownPotion/applySplash(List<MobEffectInstance>, Entity)/minus", """
                                // Paper - diff on change, used when calling the splash event for water splash potions
        """);
    }
}
