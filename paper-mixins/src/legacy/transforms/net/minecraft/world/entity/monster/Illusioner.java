package io.papermc.paper.transforms.net.minecraft.world.entity.monster;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Illusioner implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before Illusioner/performRangedAttack(LivingEntity, float)/divide", """
                // Paper start - EntityShootBowEvent
                org.bukkit.event.entity.EntityShootBowEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callEntityShootBowEvent(this, this.getMainHandItem(), entityarrow.getPickupItem(), entityarrow, target.getUsedItemHand(), 0.8F, true);
                if (event.isCancelled()) {
                    event.getProjectile().remove();
                    return;
                }

                if (event.getProjectile() == entityarrow.getBukkitEntity()) {
                    this.level().addFreshEntity(entityarrow);
                }
                // Paper end - EntityShootBowEvent
        """);
        source.replace("after Illusioner/performRangedAttack(LivingEntity, float)/divide", "tail Illusioner/performRangedAttack(LivingEntity, float)", "");
    }
}
