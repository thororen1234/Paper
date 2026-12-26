package io.papermc.paper.transforms.net.minecraft.world.entity.ai.behavior;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class GoToWantedItem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before GoToWantedItem/create(Predicate<E>, float, boolean, int)/target", """
                                        // CraftBukkit start
                                        if (body instanceof net.minecraft.world.entity.animal.allay.Allay) {
                                            org.bukkit.event.entity.EntityTargetEvent event = org.bukkit.craftbukkit.event.CraftEventFactory.callEntityTargetEvent(body, item, org.bukkit.event.entity.EntityTargetEvent.TargetReason.CLOSEST_ENTITY);

                                            if (event.isCancelled()) {
                                                return false;
                                            }
                                            if (!(event.getTarget() instanceof org.bukkit.craftbukkit.entity.CraftItem targetItem)) { // Paper - only erase allay memory on non-item targets
                                                wantedItem.erase();
                                                return false; // Paper - only erase allay memory on non-item targets
                                            }

                                            item = targetItem.getHandle();
                                        }
                                        // CraftBukkit end
        """);
    }
}
