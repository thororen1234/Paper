package io.papermc.paper.transforms.net.minecraft.world.entity.ai.goal;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BreakDoorGoal implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before BreakDoorGoal/tick()/call removeBlock", """
                    // CraftBukkit start
                    if (org.bukkit.craftbukkit.event.CraftEventFactory.callEntityBreakDoorEvent(this.mob, this.doorPos, this.mob.level().getFluidState(this.doorPos).createLegacyBlock()).isCancelled()) { // Paper - fix wrong block state
                        this.start();
                        return;
                    }
                    // CraftBukkit end
                    final net.minecraft.world.level.block.state.BlockState oldState = this.mob.level().getBlockState(this.doorPos); // Paper - fix MC-263999
        """);
        if (source.version().equals("26.3")) {
            source.replace("BreakDoorGoal/tick()/call getBlockState", """
                        this.mob.level().levelEvent(LevelEvent.PARTICLES_AND_SOUND_DESTROY_BLOCK, this.doorPos, Block.getId(oldState)); // Paper - fix MC-263999
            """);
        } else {
            source.replace("BreakDoorGoal/tick()/call getBlockState", """
                        LevelEvent.playParticlesAndSoundDestroyBlock(this.mob, this.mob.level(), this.doorPos, oldState); // Paper - fix MC-263999
            """);
        }
    }
}
