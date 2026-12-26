package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BushBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after access Tag", """
        import net.minecraft.server.level.ServerLevel;
        """);
        source.replace("after BushBlock/updateShape(BlockState, Direction, BlockState, LevelAccessor, BlockPos, BlockPos)/call canSurvive", "after BushBlock/updateShape(BlockState, Direction, BlockState, LevelAccessor, BlockPos, BlockPos)/call isCancelled", """
                    if (!(world instanceof ServerLevel && ((ServerLevel) world).hasPhysicsEvent) || !org.bukkit.craftbukkit.event.CraftEventFactory.callBlockPhysicsEvent(world, pos).isCancelled()) { // Paper
        """);
    }
}
