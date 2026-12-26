package io.papermc.paper.transforms.net.minecraft.world.level.block.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ContainerOpenersCounter implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after ContainerOpenersCounter/maxInteractionRange", """
            // CraftBukkit start
            public boolean opened;
            public void onOpenAPI(Level level, BlockPos pos, BlockState blockState) {
                this.onOpen(level, pos, blockState);
            }

            public void onCloseAPI(Level level, BlockPos pos, BlockState blockState) {
                this.onClose(level, pos, blockState);
            }

            public void openerCountChangedAPI(Level level, BlockPos pos, BlockState blockState, int previous, int current) {
                this.openerCountChanged(level, pos, blockState, previous, current);
            }
            // CraftBukkit end
        """);
        source.insert("before ContainerOpenersCounter/isOwnContainer(Player)", """
            // Paper start - delay close callbacks
            public boolean delayCallbacks() {
                return false;
            }
            // Paper end - delay close callbacks

        """);
        source.insert("before ContainerOpenersCounter/incrementOpeners(LivingEntity, Level, BlockPos, BlockState, double)/equal_to", """

                // Paper start - Call BlockRedstoneEvent
                if (blockState.is(net.minecraft.world.level.block.Blocks.TRAPPED_CHEST)) {
                    int oldCurrent = Math.clamp(previous, 0, 15);
                    int newCurrent = Math.clamp(this.openCount, 0, 15);

                    if (oldCurrent != newCurrent) {
                        org.bukkit.craftbukkit.event.CraftEventFactory.callRedstoneChange(level, pos, oldCurrent, newCurrent);
                    }
                }
                // Paper end - Call BlockRedstoneEvent

        """);
        source.insert("before ContainerOpenersCounter/decrementOpeners(LivingEntity, Level, BlockPos, BlockState)/previous", """
                // Paper start - delay close callbacks
                if (this.delayCallbacks()) {
                    scheduleRecheck(level, pos, blockState, 1);
                    return;
                }
                // Paper end - delay close callbacks
                if (this.openCount == 0) return; // Paper - Prevent ContainerOpenersCounter openCount from going negative
        """);
        source.insert("before ContainerOpenersCounter/decrementOpeners(LivingEntity, Level, BlockPos, BlockState)/equal_to", """

                // Paper start - Call BlockRedstoneEvent
                if (blockState.is(net.minecraft.world.level.block.Blocks.TRAPPED_CHEST)) {
                    int oldCurrent = Math.clamp(previous, 0, 15);
                    int newCurrent = Math.clamp(this.openCount, 0, 15);

                    if (oldCurrent != newCurrent) {
                        org.bukkit.craftbukkit.event.CraftEventFactory.callRedstoneChange(level, pos, oldCurrent, newCurrent);
                    }
                }
                // Paper end - Call BlockRedstoneEvent

        """);
        source.insert("before ContainerOpenersCounter/recheckOpeners(Level, BlockPos, BlockState)/prevCount", """
                if (this.opened) openCount++; // CraftBukkit - add dummy count from API
        """);
        source.insert("before ContainerOpenersCounter/recheckOpeners(Level, BlockPos, BlockState)/isOpen", """
                    // Paper start - Call BlockRedstoneEvent
                    if (blockState.is(net.minecraft.world.level.block.Blocks.TRAPPED_CHEST)) {
                        int oldCurrent = Math.clamp(prevCount, 0, 15);
                        int newCurrent = Math.clamp(openCount, 0, 15);

                        if (oldCurrent != newCurrent) {
                            org.bukkit.craftbukkit.event.CraftEventFactory.callRedstoneChange(level, pos, oldCurrent, newCurrent);
                        }
                    }
                    // Paper end - Call BlockRedstoneEvent

        """);
        source.replace("ContainerOpenersCounter/scheduleRecheck(Level, BlockPos, BlockState)/call getBlock", """
                // Paper start - delay close callbacks
                scheduleRecheck(level, blockPos, blockState, 5);
            }
            private static void scheduleRecheck(final Level level, final BlockPos blockPos, final BlockState blockState, final int delay) {
                level.scheduleTick(blockPos, blockState.getBlock(), delay);
                // Paper end - delay close callbacks
        """);
    }
}
