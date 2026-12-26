package io.papermc.paper.transforms.net.minecraft.world.entity.ai.behavior;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class GoToWantedItem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before GoToWantedItem/create(Predicate<E>, float, boolean, int)/int_literal", """
                                        // CraftBukkit start
                                        if (entity instanceof net.minecraft.world.entity.animal.allay.Allay) {
                                            org.bukkit.event.entity.EntityTargetEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callEntityTargetEvent(entity, itemEntity, org.bukkit.event.entity.EntityTargetEvent.TargetReason.CLOSEST_ENTITY);

                                            if (event.isCancelled()) {
                                                return false;
                                            }
                                            if (!(event.getTarget() instanceof org.bukkit.craftbukkit.entity.CraftItem targetItem)) { // Paper - only erase allay memory on non-item targets
                                                nearestVisibleWantedItem.erase();
                                                return false; // Paper - only erase allay memory on non-item targets
                                            }

                                            itemEntity = targetItem.getHandle();
                                        }
                                        // CraftBukkit end
        """);
    }
}
