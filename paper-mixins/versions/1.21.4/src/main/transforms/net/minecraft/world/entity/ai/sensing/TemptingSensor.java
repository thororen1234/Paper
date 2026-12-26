package io.papermc.paper.transforms.net.minecraft.world.entity.ai.sensing;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TemptingSensor implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before TemptingSensor", """
        // CraftBukkit start
        import org.bukkit.craftbukkit.entity.CraftHumanEntity;
        import org.bukkit.craftbukkit.event.CraftEventFactory;
        import org.bukkit.entity.HumanEntity;
        import org.bukkit.event.entity.EntityTargetEvent;
        import org.bukkit.event.entity.EntityTargetLivingEntityEvent;
        // CraftBukkit end

        """);
        source.replace("TemptingSensor/doTick(ServerLevel, PathfinderMob)/use player", """
                    // CraftBukkit start
                    EntityTargetLivingEntityEvent event = CraftEventFactory.callEntityTargetLivingEvent(entity, player, EntityTargetEvent.TargetReason.TEMPT);
                    if (event.isCancelled()) {
                        return;
                    }
                    if (event.getTarget() instanceof HumanEntity) {
                        brain.setMemory(MemoryModuleType.TEMPTING_PLAYER, ((CraftHumanEntity) event.getTarget()).getHandle());
                    } else {
                        brain.eraseMemory(MemoryModuleType.TEMPTING_PLAYER);
                    }
                    // CraftBukkit end
        """);
    }
}
