package io.papermc.paper.transforms.net.minecraft.world.entity.ai.behavior;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BabyFollowAdult implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before BabyFollowAdult/create(UniformInt, Function<LivingEntity, Float>, MemoryModuleType<? extends LivingEntity>, boolean)/target", """
                                        // CraftBukkit start
                                        org.bukkit.event.entity.EntityTargetLivingEntityEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callEntityTargetLivingEvent(body, adult, org.bukkit.event.entity.EntityTargetEvent.TargetReason.FOLLOW_LEADER);
                                        if (event.isCancelled()) {
                                            return false;
                                        }
                                        if (event.getTarget() == null) {
                                            walkTarget.erase();
                                            return true;
                                        }
                                        adult = ((org.bukkit.craftbukkit.entity.CraftLivingEntity) event.getTarget()).getHandle();
                                        // CraftBukkit end
        """);
    }
}
