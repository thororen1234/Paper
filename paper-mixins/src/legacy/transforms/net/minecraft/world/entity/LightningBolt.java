package io.papermc.paper.transforms.net.minecraft.world.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LightningBolt implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after LightningBolt/blocksSetOnFire", """
            public boolean isEffect; // Paper - Properly handle lightning effects api
        """);
        source.replace("after LightningBolt/tick()/call tick", "before LightningBolt/tick()/call isClientSide", """
                if (!this.isEffect && this.life == 2) { // Paper - Properly handle lightning effects api
        """);
        source.replace("after LightningBolt/tick()/call powerLightningRod", "before LightningBolt/tick()/call gameEvent", """
                        LightningBolt.clearCopperOnLightningStrike(this.level(), this.getStrikePosition(), this); // Paper - Call EntityChangeBlockEvent
        """);
        source.replace("LightningBolt/tick()/greater_than_equal", """
                if (this.life >= 0 && !this.isEffect) { // CraftBukkit - add !this.visualOnly // Paper - Properly handle lightning effects api
        """);
        source.replace("head LightningBolt/spawnFire(int)", "before LightningBolt/spawnFire(int)/blockposition", """
                if (!this.visualOnly && !this.isEffect && !this.level().isClientSide && this.level().getGameRules().getBoolean(GameRules.RULE_DOFIRETICK)) { // Paper - Properly handle lightning effects api
        """);
        source.replace("before LightningBolt/clearCopperOnLightningStrike(Level, BlockPos)", "head LightningBolt/clearCopperOnLightningStrike(Level, BlockPos)", """
            private static void clearCopperOnLightningStrike(Level world, BlockPos pos, Entity lightning) { // Paper - Call EntityChangeBlockEvent
        """);
        source.replace("after LightningBolt/clearCopperOnLightningStrike(Level, BlockPos)/instance_of", "after LightningBolt/clearCopperOnLightningStrike(Level, BlockPos)/call getFirst", """
                    // Paper start - Call EntityChangeBlockEvent
                    BlockState newBlock = WeatheringCopper.getFirst(world.getBlockState(blockposition1));
                    if (CraftEventFactory.callEntityChangeBlockEvent(lightning, blockposition1, newBlock)) {
                        world.setBlockAndUpdate(blockposition1, newBlock);
                    }
                    // Paper end - Call EntityChangeBlockEvent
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
                    if (CraftEventFactory.callEntityChangeBlockEvent(lightning, blockposition1Final, iblockdata1)) // Paper - call EntityChangeBlockEvent
        """);
    }
}
