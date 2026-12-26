package io.papermc.paper.transforms.net.minecraft.world.entity.ai.behavior;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class StartAttacking implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before StartAttacking/create(StartAttacking.StartAttackingCondition<E>, StartAttacking.TargetFinder<E>)/call set", """
                                        // CraftBukkit start
                                        org.bukkit.event.entity.EntityTargetEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callEntityTargetLivingEvent(entity, livingEntity, (livingEntity instanceof net.minecraft.server.level.ServerPlayer) ? org.bukkit.event.entity.EntityTargetEvent.TargetReason.CLOSEST_PLAYER : org.bukkit.event.entity.EntityTargetEvent.TargetReason.CLOSEST_ENTITY);
                                        if (event.isCancelled()) {
                                            return false;
                                        }
                                        if (event.getTarget() == null) {
                                            memoryAccessor.erase();
                                            return true;
                                        }
                                        livingEntity = ((org.bukkit.craftbukkit.entity.CraftLivingEntity) event.getTarget()).getHandle();
                                        // CraftBukkit end
        """);
    }
}
