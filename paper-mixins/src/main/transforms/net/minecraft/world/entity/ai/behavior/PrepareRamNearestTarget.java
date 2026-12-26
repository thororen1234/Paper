package io.papermc.paper.transforms.net.minecraft.world.entity.ai.behavior;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PrepareRamNearestTarget implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before PrepareRamNearestTarget/start(ServerLevel, PathfinderMob, long)/call chooseRamPosition", """
                    // CraftBukkit start
                    .map((livingEntity) -> {
                        org.bukkit.event.entity.EntityTargetEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callEntityTargetLivingEvent(body, livingEntity, (livingEntity instanceof net.minecraft.server.level.ServerPlayer) ? org.bukkit.event.entity.EntityTargetEvent.TargetReason.CLOSEST_PLAYER : org.bukkit.event.entity.EntityTargetEvent.TargetReason.CLOSEST_ENTITY);
                        if (event.isCancelled() || event.getTarget() == null) {
                            return null;
                        }
                        livingEntity = ((org.bukkit.craftbukkit.entity.CraftLivingEntity) event.getTarget()).getHandle();
                        return livingEntity;
                    })
                    // CraftBukkit end
        """);
    }
}
