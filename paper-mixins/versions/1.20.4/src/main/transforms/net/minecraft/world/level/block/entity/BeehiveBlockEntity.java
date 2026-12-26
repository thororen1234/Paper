package io.papermc.paper.transforms.net.minecraft.world.level.block.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BeehiveBlockEntity implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before BeehiveBlockEntity/getHoneyLevel(BlockState)", """
            // Paper start - Add EntityBlockStorage clearEntities
            public void clearBees() {
                this.stored.clear();
            }
            // Paper end - Add EntityBlockStorage clearEntities
        """);
        source.replace("BeehiveBlockEntity/releaseBee(Level, BlockPos, BlockState, BeehiveBlockEntity.BeeData, List<Entity>, BeehiveBlockEntity.BeeReleaseStatus, BlockPos, boolean)/call setValue", """
                                                // Paper start - Fire EntityChangeBlockEvent in more places
                                                BlockState newBlockState = iblockdata.setValue(BeehiveBlock.HONEY_LEVEL, i + j);

                                                if (org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(entitybee, blockposition, newBlockState)) {
                                                    world.setBlockAndUpdate(blockposition, newBlockState);
                                                }
                                                // Paper end - Fire EntityChangeBlockEvent in more places
        """);
        source.insert("head BeehiveBlockEntity/setBeeReleaseData(int, Bee)", """
                if (!bee.ageLocked) { // Paper - Honor ageLock
        """);
        source.insert("after BeehiveBlockEntity/setBeeReleaseData(int, Bee)/if", """
                } // Paper - Honor ageLock
        """);
        source.replace("after BeehiveBlockEntity/tickOccupants(Level, BlockPos, BlockState, List<BeehiveBlockEntity.BeeData>, BlockPos)/call next", "after BeehiveBlockEntity/tickOccupants(Level, BlockPos, BlockState, List<BeehiveBlockEntity.BeeData>, BlockPos)/greater_than", """
                    if (tileentitybeehive_hivebee.exitTickCounter > tileentitybeehive_hivebee.minOccupationTicks) { // Paper - Fix bees aging inside hives; use exitTickCounter
        """);
        source.replace("BeehiveBlockEntity/tickOccupants(Level, BlockPos, BlockState, List<BeehiveBlockEntity.BeeData>, BlockPos)/divide", """
                            tileentitybeehive_hivebee.exitTickCounter = tileentitybeehive_hivebee.minOccupationTicks / 2; // Not strictly Vanilla behaviour in cases where bees cannot spawn but still reasonable // Paper - Fix bees aging inside hives; use exitTickCounter to keep actual bee life
        """);
        source.insert("after BeehiveBlockEntity/tickOccupants(Level, BlockPos, BlockState, List<BeehiveBlockEntity.BeeData>, BlockPos)/if [1/3]", """
                    tileentitybeehive_hivebee.exitTickCounter++; // Paper - Fix bees aging inside hives
        """);
        source.insert("after BeehiveBlockEntity/BeeData/ticksInHive", """
                int exitTickCounter; // Paper - Fix bees aging inside hives; separate counter for checking if bee should exit to reduce exit attempts
        """);
        source.insert("after BeehiveBlockEntity/BeeData/<init>(CompoundTag, int, int)/use ticksInHive", """
                    this.exitTickCounter = ticksInHive; // Paper - Fix bees aging inside hives
        """);
    }
}
