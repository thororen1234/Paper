package io.papermc.paper.transforms.net.minecraft.world.level.block.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ContainerOpenersCounter implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after ContainerOpenersCounter/maxInteractionRange", """
            public boolean opened; // CraftBukkit
        """);
        source.insert("tail ContainerOpenersCounter/isOwnContainer(Player)", """
            // CraftBukkit start
            public void onAPIOpen(Level level, BlockPos blockPos, BlockState blockState) {
                this.onOpen(level, blockPos, blockState);
            }

            public void onAPIClose(Level level, BlockPos blockPos, BlockState blockState) {
                this.onClose(level, blockPos, blockState);
            }

            public void openerAPICountChanged(Level level, BlockPos blockPos, BlockState blockState, int count, int openCount) {
                this.openerCountChanged(level, blockPos, blockState, count, openCount);
            }
            // CraftBukkit end

        """);
        source.insert("head ContainerOpenersCounter/incrementOpeners(Player, Level, BlockPos, BlockState)", """
                int oldPower = Math.max(0, Math.min(15, this.openCount)); // CraftBukkit - Get power before new viewer is added
        """);
        source.insert("before ContainerOpenersCounter/incrementOpeners(Player, Level, BlockPos, BlockState)/if", """

                // CraftBukkit start - Call redstone event
                if (level.getBlockState(pos).is(net.minecraft.world.level.block.Blocks.TRAPPED_CHEST)) {
                    int newPower = Math.max(0, Math.min(15, this.openCount));

                    if (oldPower != newPower) {
                        org.bukkit.craftbukkit.event.CraftEventFactory.callRedstoneChange(level, pos, oldPower, newPower);
                    }
                }
                // CraftBukkit end

        """);
        source.insert("head ContainerOpenersCounter/decrementOpeners(Player, Level, BlockPos, BlockState)", """
                int oldPower = Math.max(0, Math.min(15, this.openCount)); // CraftBukkit - Get power before new viewer is added
                if (this.openCount == 0) return; // Paper - Prevent ContainerOpenersCounter openCount from going negative
        """);
        source.insert("before ContainerOpenersCounter/decrementOpeners(Player, Level, BlockPos, BlockState)/if", """

                // CraftBukkit start - Call redstone event
                if (level.getBlockState(pos).is(net.minecraft.world.level.block.Blocks.TRAPPED_CHEST)) {
                    int newPower = Math.max(0, Math.min(15, this.openCount));

                    if (oldPower != newPower) {
                        org.bukkit.craftbukkit.event.CraftEventFactory.callRedstoneChange(level, pos, oldPower, newPower);
                    }
                }
                // CraftBukkit end

        """);
        source.insert("before ContainerOpenersCounter/recheckOpeners(Level, BlockPos, BlockState)/i", """
                if (this.opened) size++; // CraftBukkit - add dummy count from API
        """);
    }
}
