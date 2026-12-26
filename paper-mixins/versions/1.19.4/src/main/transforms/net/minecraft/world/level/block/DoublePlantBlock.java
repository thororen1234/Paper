package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DoublePlantBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before DoublePlantBlock/preventCreativeDropFromBottomPart(Level, BlockPos, BlockState, Player)/call isCancelled", "before DoublePlantBlock/preventCreativeDropFromBottomPart(Level, BlockPos, BlockState, Player)/return", """
                if (((net.minecraft.server.level.ServerLevel)world).hasPhysicsEvent && org.bukkit.craftbukkit.event.CraftEventFactory.callBlockPhysicsEvent(world, pos).isCancelled()) { // Paper
        """);
    }
}
