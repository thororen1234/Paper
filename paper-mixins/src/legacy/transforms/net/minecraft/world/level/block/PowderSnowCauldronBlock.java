package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class PowderSnowCauldronBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("head PowderSnowCauldronBlock/handleEntityOnFireInside(BlockState, Level, BlockPos)", """
            @Deprecated // Paper - use #handleEntityOnFireInsideWithEvent
        """);
        source.insert("tail PowderSnowCauldronBlock", """
            // Paper - replace powdered snow with water (taken from #handleEntityOnFireInside)
            @Override
            protected boolean handleEntityOnFireInsideWithEvent(BlockState state, Level world, BlockPos pos, net.minecraft.world.entity.Entity entity) {
                return super.handleEntityOnFireInsideWithEvent(Blocks.WATER_CAULDRON.defaultBlockState().setValue(LEVEL, state.getValue(LEVEL)), world, pos, entity);
            }
            // Paper end
        """);
    }
}
