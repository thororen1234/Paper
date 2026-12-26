package io.papermc.paper.transforms.net.minecraft.world.entity.monster;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class EntityRavager implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("EntityRavager/initPathfinder()/new_array", """
                this.targetSelector.a(2, (new PathfinderGoalHurtByTarget(this, new Class[]{EntityRaider.class})).a(new Class[0])); // CraftBukkit - decompile error
        """);
        source.replace("head EntityRavager/getRidingPassenger()/block", "tail EntityRavager/getRidingPassenger()", """
                return this.passengers.isEmpty() ? null : (Entity) this.passengers.get(0); // Paper - do not copy list
        """);
        source.replace("before EntityRavager/movementTick()/instance_of", "before EntityRavager/movementTick()/call a", """
                            if (block instanceof BlockLeaves && !org.bukkit.craftbukkit.event.CraftEventFactory.callEntityChangeBlockEvent(this, blockposition, net.minecraft.world.level.block.Blocks.AIR.getBlockData()).isCancelled()) { // CraftBukkit
        """);
    }
}
