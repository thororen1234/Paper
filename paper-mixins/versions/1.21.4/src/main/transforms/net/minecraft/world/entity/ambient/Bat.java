package io.papermc.paper.transforms.net.minecraft.world.entity.ambient;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Bat implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head Bat/isPushable()", "after Bat/isPushable()/modifiers", """
            public boolean isCollidable(boolean ignoreClimbing) { // Paper - Climbing should not bypass cramming gamerule
        """);
        source.replace("Bat/customServerAiStep(ServerLevel)/call getNearestPlayer", """
                        if (level.getNearestPlayer(BAT_RESTING_TARGETING, this) != null && org.bukkit.craftbukkit.event.CraftEventFactory.handleBatToggleSleepEvent(this, true)) { // CraftBukkit - Call BatToggleSleepEvent
        """);
        source.replace("tail Bat/customServerAiStep(ServerLevel)/block [3/12]", "after Bat/customServerAiStep(ServerLevel)/block [3/12]", """
                    } else if (org.bukkit.craftbukkit.event.CraftEventFactory.handleBatToggleSleepEvent(this, true)) { // CraftBukkit - Call BatToggleSleepEvent
        """);
        source.replace("after Bat/customServerAiStep(ServerLevel)/use f1", "after Bat/customServerAiStep(ServerLevel)/equal_to [3/3]", """
                    if (this.random.nextInt(100) == 0 && level.getBlockState(blockPos1).isRedstoneConductor(level, blockPos1) && org.bukkit.craftbukkit.event.CraftEventFactory.handleBatToggleSleepEvent(this, false)) { // CraftBukkit - Call BatToggleSleepEvent
        """);
        source.replace("Bat/hurtServer(ServerLevel, DamageSource, float)/call isResting", """
                    if (this.isResting() && org.bukkit.craftbukkit.event.CraftEventFactory.handleBatToggleSleepEvent(this, true)) { // CraftBukkit - Call BatToggleSleepEvent
        """);
    }
}
