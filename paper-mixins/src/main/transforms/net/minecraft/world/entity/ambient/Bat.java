package io.papermc.paper.transforms.net.minecraft.world.entity.ambient;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class Bat implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("Bat/isPushable()/primitive_type", """
            public boolean isCollidable(boolean ignoreClimbing) { // Paper - Climbing should not bypass cramming gamerule
        """);
        source.replace("Bat/customServerAiStep(ServerLevel)/call getNearestPlayer", """
                        if (level.getNearestPlayer(BAT_RESTING_TARGETING, this) != null && org.bukkit.craftbukkit.event.CraftEventFactory.handleBatToggleSleepEvent(this, true)) { // CraftBukkit - Call BatToggleSleepEvent
        """);
        source.replace("before Bat/customServerAiStep(ServerLevel)/block [7/12]", "after Bat/customServerAiStep(ServerLevel)/block [3/12]", """
                    } else if (org.bukkit.craftbukkit.event.CraftEventFactory.handleBatToggleSleepEvent(this, true)) { // CraftBukkit - Call BatToggleSleepEvent
        """);
        source.replace("Bat/customServerAiStep(ServerLevel)/call nextInt [7/7]", """
                    if (this.random.nextInt(100) == 0 && level.getBlockState(above).isRedstoneConductor(level, above) && org.bukkit.craftbukkit.event.CraftEventFactory.handleBatToggleSleepEvent(this, false)) { // CraftBukkit - Call BatToggleSleepEvent
        """);
        source.replace("Bat/hurtServer(ServerLevel, DamageSource, float)/call isResting", """
                if (this.isResting() && org.bukkit.craftbukkit.event.CraftEventFactory.handleBatToggleSleepEvent(this, true)) { // CraftBukkit - Call BatToggleSleepEvent
        """);
    }
}
