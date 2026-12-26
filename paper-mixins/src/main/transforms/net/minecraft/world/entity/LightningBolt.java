package io.papermc.paper.transforms.net.minecraft.world.entity;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LightningBolt implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after LightningBolt/blocksSetOnFire", "    public boolean isEffect; // Paper - Properly handle lightning effects api\n");
        source.replace("LightningBolt/tick()/equal_to [1/3]", "        if (!this.isEffect && this.life == 2) { // Paper - Properly handle lightning effects api\n");
        source.replace("LightningBolt/tick()/call getStrikePosition", """
                        clearCopperOnLightningStrike(this.level(), this.getStrikePosition(), this); // Paper - Call EntityChangeBlockEvent
        """);
        source.replace("LightningBolt/tick()/call discard", """
                        this.discard(org.bukkit.event.entity.EntityRemoveEvent.Cause.DESPAWN); // CraftBukkit - add Bukkit remove cause
        """);
        source.replace("LightningBolt/tick()/greater_than_equal", "        if (this.life >= 0 && !this.isEffect) { // Paper - Properly handle lightning effects api\n");
        source.replace("LightningBolt/tick()/access visualOnly", """
                    } else if (!this.visualOnly && !this.isEffect) { // Paper - Properly handle lightning effects api
        """);
        source.replace("LightningBolt/spawnFire(int)/call level", """
                if (!this.visualOnly && !this.isEffect && this.level() instanceof ServerLevel level) { // Paper - Properly handle lightning effects api
        """);
        source.insert("before LightningBolt/spawnFire(int)/call setBlockAndUpdate [1/2]", """
                            if (!org.bukkit.craftbukkit.event.CraftEventFactory.callBlockIgniteEvent(this.level(), var7, this).isCancelled()) { // CraftBukkit
        """);
        source.insert("after LightningBolt/spawnFire(int)/postfix_increment [1/3]", "                    } // CraftBukkit\n");
        source.insert("before LightningBolt/spawnFire(int)/call setBlockAndUpdate [2/2]", """
                                if (!org.bukkit.craftbukkit.event.CraftEventFactory.callBlockIgniteEvent(this.level(), nearbyPos, this).isCancelled()) { // CraftBukkit
        """);
        source.insert("after LightningBolt/spawnFire(int)/postfix_increment [3/3]", "                        } // CraftBukkit\n");
        source.replace("LightningBolt/clearCopperOnLightningStrike(Level, BlockPos)/level", """
            private static void clearCopperOnLightningStrike(final Level level, final BlockPos struckPos, final Entity lightning) { // Paper - Call EntityChangeBlockEvent
        """);
        source.replace("LightningBolt/clearCopperOnLightningStrike(Level, BlockPos)/call getFirst", """
                        // Paper start - Call EntityChangeBlockEvent
                        BlockState newBlockState = WeatheringCopper.getFirst(level.getBlockState(struckPos));
                        if (org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(lightning, struckPos, newBlockState)) {
                            level.setBlockAndUpdate(struckPos, newBlockState);
                        }
                        // Paper end - Call EntityChangeBlockEvent
        """);
        source.replace("LightningBolt/clearCopperOnLightningStrike(Level, BlockPos)/call randomWalkCleaningCopper", """
                        randomWalkCleaningCopper(level, struckPos, workPos, stepCount, lightning); // Paper - transmit LightningBolt instance to call EntityChangeBlockEvent
        """);
        source.replace("LightningBolt/randomWalkCleaningCopper(Level, BlockPos, BlockPos.MutableBlockPos, int)/level", """
                final Level level, final BlockPos originalStrikePos, final BlockPos.MutableBlockPos workPos, final int stepCount, final Entity lightning // Paper - transmit LightningBolt instance to call EntityChangeBlockEvent
        """);
        source.replace("LightningBolt/randomWalkCleaningCopper(Level, BlockPos, BlockPos.MutableBlockPos, int)/call randomStepCleaningCopper", """
                    Optional<BlockPos> stepPos = randomStepCleaningCopper(level, workPos, lightning); // Paper - transmit LightningBolt instance to call EntityChangeBlockEvent
        """);
        source.replace("LightningBolt/randomStepCleaningCopper(Level, BlockPos)/pos", """
            private static Optional<BlockPos> randomStepCleaningCopper(final Level level, final BlockPos pos, final Entity lightning) { // Paper - transmit LightningBolt instance to call EntityChangeBlockEvent
        """);
        source.replace("LightningBolt/randomStepCleaningCopper(Level, BlockPos)/call ifPresent", """
                        // Paper start - call EntityChangeBlockEvent
                        WeatheringCopper.getPrevious(state).ifPresent(s -> {
                            if (org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(lightning, candidate, s)) {
                                level.setBlockAndUpdate(candidate, s);
                            }
                        });
                        // Paper end - call EntityChangeBlockEvent
        """);
    }
}
