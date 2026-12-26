package io.papermc.paper.transforms.net.minecraft.world.entity.ai.goal;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BreakDoorGoal implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before BreakDoorGoal/tick()/boolean_literal", """
                    // CraftBukkit start
                    if (org.bukkit.craftbukkit.event.CraftEventFactory.callEntityBreakDoorEvent(this.mob, this.doorPos, this.mob.level().getFluidState(this.doorPos).createLegacyBlock()).isCancelled()) { // Paper - fix wrong block state
                        this.start();
                        return;
                    }
                    // CraftBukkit end
                    final net.minecraft.world.level.block.state.BlockState oldState = this.mob.level().getBlockState(this.doorPos); // Paper - fix MC-263999
        """);
        source.replace("BreakDoorGoal/tick()/use Block", """
                    this.mob.level().levelEvent(2001, this.doorPos, Block.getId(oldState)); // Paper - fix MC-263999
        """);
    }
}
