package io.papermc.paper.transforms.net.minecraft.world.entity.ai.behavior;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BabyFollowAdult implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("BabyFollowAdult/create(UniformInt, Function<LivingEntity, Float>)/call get", """
                                LivingEntity ageableMob = instance.get(nearestVisibleAdult); // CraftBukkit - type
        """);
        source.insert("before BabyFollowAdult/create(UniformInt, Function<LivingEntity, Float>)/walkTarget1", """
                                    // CraftBukkit start
                                    org.bukkit.event.entity.EntityTargetLivingEntityEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callEntityTargetLivingEvent(mob, ageableMob, org.bukkit.event.entity.EntityTargetEvent.TargetReason.FOLLOW_LEADER);
                                    if (event.isCancelled()) {
                                        return false;
                                    }
                                    if (event.getTarget() == null) {
                                        nearestVisibleAdult.erase();
                                        return true;
                                    }
                                    ageableMob = ((org.bukkit.craftbukkit.entity.CraftLivingEntity) event.getTarget()).getHandle();
                                    // CraftBukkit end
        """);
    }
}
