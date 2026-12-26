package io.papermc.paper.transforms.net.minecraft.world.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LightningBolt implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after LightningBolt/tick()/call powerLightningRod", "before LightningBolt/tick()/call gameEvent", """
                        LightningBolt.clearCopperOnLightningStrike(this.level, this.getStrikePosition(), this); // Paper - transmit LightningBolt instance to call EntityChangeBlockEvent
        """);
        source.replace("before LightningBolt/clearCopperOnLightningStrike(Level, BlockPos)", "head LightningBolt/clearCopperOnLightningStrike(Level, BlockPos)", """
            private static void clearCopperOnLightningStrike(Level world, BlockPos pos, Entity lightning) { // Paper - transmit LightningBolt instance to call EntityChangeBlockEvent
        """);
        source.replace("after LightningBolt/clearCopperOnLightningStrike(Level, BlockPos)/instance_of", "after LightningBolt/clearCopperOnLightningStrike(Level, BlockPos)/call getFirst", """
                    // Paper start - call EntityChangeBlockEvent
                    BlockState newBlock = WeatheringCopper.getFirst(world.getBlockState(blockposition1));
                    if (!CraftEventFactory.callEntityChangeBlockEvent(lightning, blockposition1, newBlock).isCancelled()) {
                        world.setBlockAndUpdate(blockposition1, newBlock);
                    }
                    // Paper end
        """);
        source.replace("LightningBolt/clearCopperOnLightningStrike(Level, BlockPos)/call randomWalkCleaningCopper", """
                        LightningBolt.randomWalkCleaningCopper(world, blockposition1, blockposition_mutableblockposition, k, lightning); // Paper - transmit LightningBolt instance to call EntityChangeBlockEvent
        """);
        source.replace("before LightningBolt/randomWalkCleaningCopper(Level, BlockPos, BlockPos.MutableBlockPos, int)", "head LightningBolt/randomWalkCleaningCopper(Level, BlockPos, BlockPos.MutableBlockPos, int)", """
            private static void randomWalkCleaningCopper(Level world, BlockPos pos, BlockPos.MutableBlockPos mutablePos, int count, Entity lightning) { // Paper - transmit LightningBolt instance to call EntityChangeBlockEvent
        """);
        source.replace("after LightningBolt/randomWalkCleaningCopper(Level, BlockPos, BlockPos.MutableBlockPos, int)/j", "after LightningBolt/randomWalkCleaningCopper(Level, BlockPos, BlockPos.MutableBlockPos, int)/optional", """
                    Optional<BlockPos> optional = LightningBolt.randomStepCleaningCopper(world, mutablePos, lightning); // Paper - transmit LightningBolt instance to call EntityChangeBlockEvent
        """);
        source.replace("before LightningBolt/randomStepCleaningCopper(Level, BlockPos)", "head LightningBolt/randomStepCleaningCopper(Level, BlockPos)", """
            private static Optional<BlockPos> randomStepCleaningCopper(Level world, BlockPos pos, Entity lightning) { // Paper - transmit LightningBolt instance to call EntityChangeBlockEvent
        """);
        source.insert("after LightningBolt/randomStepCleaningCopper(Level, BlockPos)/iblockdata1", """
                    if (!CraftEventFactory.callEntityChangeBlockEvent(lightning, blockposition1Final, iblockdata1).isCancelled()) // Paper - call EntityChangeBlockEvent
        """);
    }
}
