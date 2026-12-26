package io.papermc.paper.transforms.net.minecraft.world.item;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockItem implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before BlockItem/canPlace(BlockPlaceContext, BlockState)/defaultReturn", "before BlockItem/canPlace(BlockPlaceContext, BlockState)/player", """
                Level world = context.getLevel(); // Paper
                boolean defaultReturn = (!this.mustSurvive() || state.canSurvive(context.getLevel(), context.getClickedPos())) && world.checkEntityCollision(state, entityhuman, voxelshapecollision, context.getClickedPos(), true); // Paper
        """);
    }
}
