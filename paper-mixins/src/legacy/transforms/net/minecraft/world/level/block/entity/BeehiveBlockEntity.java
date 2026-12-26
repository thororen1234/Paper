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
        source.replace("BeehiveBlockEntity/releaseOccupant(Level, BlockPos, BlockState, BeehiveBlockEntity.Occupant, List<Entity>, BeehiveBlockEntity.BeeReleaseStatus, BlockPos, boolean)/call setValue", """
                                            // Paper start - Fire EntityChangeBlockEvent in more places
                                            BlockState newBlockState = iblockdata.setValue(BeehiveBlock.HONEY_LEVEL, i + j);

                                            if (org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(entitybee, blockposition, newBlockState)) {
                                                world.setBlockAndUpdate(blockposition, newBlockState);
                                            }
                                            // Paper end - Fire EntityChangeBlockEvent in more places
        """);
        source.replace("BeehiveBlockEntity/tickOccupants(Level, BlockPos, BlockState, List<BeehiveBlockEntity.BeeData>, BlockPos)/divide", """
                            tileentitybeehive_hivebee.exitTickCounter = tileentitybeehive_hivebee.occupant.minTicksInHive / 2; // Not strictly Vanilla behaviour in cases where bees cannot spawn but still reasonable // Paper - Fix bees aging inside hives; use exitTickCounter to keep actual bee life
        """);
        source.insert("head BeehiveBlockEntity/Occupant/setBeeReleaseData(int, Bee)", """
                    if (!beeEntity.ageLocked) { // Paper - Honor ageLock
        """);
        source.insert("tail BeehiveBlockEntity/Occupant/setBeeReleaseData(int, Bee)", """
                    } // Paper - Honor ageLock
        """);
        source.insert(
            //? if >= 1.21.3 {
            "before BeehiveBlockEntity/BeeData/ticksInHive",
            //?} else {
            /*"after BeehiveBlockEntity/BeeData/occupant",
            *///?}
            """
                private int exitTickCounter; // Paper - Fix bees aging inside hives; separate counter for checking if bee should exit to reduce exit attempts
        """);
        source.insert("tail BeehiveBlockEntity/BeeData/<init>(BeehiveBlockEntity.Occupant)", """
                    this.exitTickCounter = this.ticksInHive; // Paper - Fix bees aging inside hives
        """);
        source.replace("head BeehiveBlockEntity/BeeData/tick()", "tail BeehiveBlockEntity/BeeData/tick()", """
                    this.ticksInHive++; // Paper - Fix bees aging inside hives
                    return this.exitTickCounter++ > this.occupant.minTicksInHive; // Paper - Fix bees aging inside hives
        """);
    }
}
