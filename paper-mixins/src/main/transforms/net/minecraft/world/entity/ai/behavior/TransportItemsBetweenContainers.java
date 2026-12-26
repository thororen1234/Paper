package io.papermc.paper.transforms.net.minecraft.world.entity.ai.behavior;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class TransportItemsBetweenContainers implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("TransportItemsBetweenContainers/isTargetValidToPick(PathfinderMob, Level, BlockEntity, Set<GlobalPos>, Set<GlobalPos>, AABB)/call isContainerLocked", """
                    // Paper start - ItemTransportingEntityValidateTargetEvent
                    && !this.isContainerLocked(transportItemTarget)
                    && org.bukkit.craftbukkit.event.CraftEventFactory.callTransporterValidateTarget(body, level, transportItemTarget.pos);
                    // Paper end - ItemTransportingEntityValidateTargetEvent
        """);
        if (source.version().equals("26.3")) {
            source.replace("TransportItemsBetweenContainers/targetHasNotChanged(Level, TransportItemsBetweenContainers.TransportItemTarget)/call equals", """
                    // Paper start
                    return target.blockEntity.equals(level.getBlockEntity(target.pos)) && !isContainerRemoved(target.container);
            """);
            source.insert("before TransportItemsBetweenContainers/getConnectedTargets(TransportItemsBetweenContainers.TransportItemTarget, Level)", """
                private static boolean isContainerRemoved(final Container container) {
                    if (container instanceof net.minecraft.world.CompoundContainer compoundContainer) {
                        return isContainerRemoved(compoundContainer.container1) || isContainerRemoved(compoundContainer.container2);
                    }
                    return container instanceof BlockEntity blockEntity && blockEntity.isRemoved();
                }
                // Paper end

            """);
        } else {
            source.replace("TransportItemsBetweenContainers/targetHasNotChanged(Level, TransportItemsBetweenContainers.TransportItemTarget)/call equals", """
                    // Paper start
                    return target.blockEntity.equals(level.getBlockEntity(target.pos)) && !isContainerRemoved(target.getBlockEntityContainer(level));
            """);
            source.insert("before TransportItemsBetweenContainers/getConnectedTargets(TransportItemsBetweenContainers.TransportItemTarget, Level)", """
                private static boolean isContainerRemoved(final @Nullable Container container) {
                    if (container instanceof net.minecraft.world.CompoundContainer compoundContainer) {
                        return isContainerRemoved(compoundContainer.container1) || isContainerRemoved(compoundContainer.container2);
                    }
                    return container instanceof BlockEntity blockEntity && blockEntity.isRemoved();
                }
                // Paper end

            """);
        }
        source.insert("before TransportItemsBetweenContainers/matchesLeavingItemsRequirement(PathfinderMob, Container)/call isEmpty", """
                // Paper start - Add event for container assessment
                final io.papermc.paper.event.entity.ItemTransportingEntitySortEvent sortEvent = org.bukkit.craftbukkit.event.CraftEventFactory.createItemTransportingEntitySortEvent(body, container);
                sortEvent.callEvent();
                if (sortEvent.getResult() != org.bukkit.event.Event.Result.DEFAULT) {
                    return sortEvent.getResult() == org.bukkit.event.Event.Result.ALLOW;
                }
                // Paper end - Add event for container assessment
        """);
    }
}
