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
        source.replace("LightningBolt/tick()/call getStrikePosition", """
                        clearCopperOnLightningStrike(this.level(), this.getStrikePosition(), this); // Paper - Call EntityChangeBlockEvent
        """);
        source.replace("LightningBolt/tick()/call discard", """
                        this.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.DESPAWN); // CraftBukkit - add Bukkit remove cause
        """);
        source.replace("LightningBolt/tick()/greater_than_equal", """
                if (this.life >= 0 && !this.isEffect) { // CraftBukkit - add !this.visualOnly // Paper - Properly handle lightning effects api
        """);
        source.replace("LightningBolt/tick()/access visualOnly", """
                    } else if (!this.visualOnly && !this.isEffect) { // Paper - Properly handle lightning effects api
        """);
        source.replace("head LightningBolt/spawnFire(int)/block [3/5]", "tail LightningBolt/spawnFire(int)/block [3/5]", """
                        // CraftBukkit start - add "!visualOnly"
                        if (!this.visualOnly && !org.bukkit.craftbukkit.event.CraftEventFactory.callBlockIgniteEvent(this.level(), blockPos, this).isCancelled()) {
                            this.level().setBlockAndUpdate(blockPos, state);
                            this.blocksSetOnFire++;
                        }
                        // CraftBukkit end
        """);
        source.replace("head LightningBolt/spawnFire(int)/block [5/5]", "tail LightningBolt/spawnFire(int)/block [5/5]", """
                            // CraftBukkit start - add "!visualOnly"
                            if (!this.visualOnly && !org.bukkit.craftbukkit.event.CraftEventFactory.callBlockIgniteEvent(this.level(), blockPos1, this).isCancelled()) {
                                this.level().setBlockAndUpdate(blockPos1, state);
                                this.blocksSetOnFire++;
                            }
                            // CraftBukkit end
        """);
        source.replace("before LightningBolt/clearCopperOnLightningStrike(Level, BlockPos)", "after LightningBolt/clearCopperOnLightningStrike(Level, BlockPos)/pos", """
            private static void clearCopperOnLightningStrike(Level level, BlockPos pos, Entity lightning) { // Paper - Call EntityChangeBlockEvent
        """);
        source.replace("LightningBolt/clearCopperOnLightningStrike(Level, BlockPos)/call getFirst", """
                    // Paper start - Call EntityChangeBlockEvent
                    BlockState newBlockState = WeatheringCopper.getFirst(level.getBlockState(blockPos));
                    if (org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(lightning, blockPos, newBlockState)) {
                        level.setBlockAndUpdate(blockPos, newBlockState);
                    }
                    // Paper end - Call EntityChangeBlockEvent
        """);
        source.replace("LightningBolt/clearCopperOnLightningStrike(Level, BlockPos)/use i2", """
                        randomWalkCleaningCopper(level, blockPos, mutableBlockPos, i2, lightning); // Paper - transmit LightningBolt instance to call EntityChangeBlockEvent
        """);
        source.replace("before LightningBolt/randomWalkCleaningCopper(Level, BlockPos, BlockPos.MutableBlockPos, int)", "after LightningBolt/randomWalkCleaningCopper(Level, BlockPos, BlockPos.MutableBlockPos, int)/pos", """
            private static void randomWalkCleaningCopper(Level level, BlockPos pos, BlockPos.MutableBlockPos mutable, int steps, Entity lightning) { // Paper - transmit LightningBolt instance to call EntityChangeBlockEvent
        """);
        source.replace("LightningBolt/randomWalkCleaningCopper(Level, BlockPos, BlockPos.MutableBlockPos, int)/optional", """
                    Optional<BlockPos> optional = randomStepCleaningCopper(level, mutable, lightning); // Paper - transmit LightningBolt instance to call EntityChangeBlockEvent
        """);
        source.replace("before LightningBolt/randomStepCleaningCopper(Level, BlockPos)", "after LightningBolt/randomStepCleaningCopper(Level, BlockPos)/pos", """
            private static Optional<BlockPos> randomStepCleaningCopper(Level level, BlockPos pos, Entity lightning) { // Paper - transmit LightningBolt instance to call EntityChangeBlockEvent
        """);
        source.replace("LightningBolt/randomStepCleaningCopper(Level, BlockPos)/blockState1", """
                        // Paper start - call EntityChangeBlockEvent
                        WeatheringCopper.getPrevious(blockState).ifPresent(blockState1 -> {
                            if (org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(lightning, blockPos, blockState1)) {
                                level.setBlockAndUpdate(blockPos, blockState1);
                            }
                        });
                        // Paper end - call EntityChangeBlockEvent
        """);
    }
}
