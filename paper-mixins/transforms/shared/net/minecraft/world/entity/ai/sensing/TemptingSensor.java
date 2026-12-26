package io.papermc.paper.transforms.net.minecraft.world.entity.ai.sensing;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TemptingSensor implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("TemptingSensor/doTick(ServerLevel, PathfinderMob)/call setMemory", """
                    // CraftBukkit start
                    org.bukkit.event.entity.EntityTargetLivingEntityEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callEntityTargetLivingEvent(
                        body, player, org.bukkit.event.entity.EntityTargetEvent.TargetReason.TEMPT
                    );
                    if (event.isCancelled()) {
                        return;
                    }
                    if (event.getTarget() instanceof org.bukkit.craftbukkit.entity.CraftHumanEntity target) {
                        brain.setMemory(MemoryModuleType.TEMPTING_PLAYER, target.getHandle());
                    } else {
                        brain.eraseMemory(MemoryModuleType.TEMPTING_PLAYER);
                    }
                    // CraftBukkit end
        """);
    }
}
