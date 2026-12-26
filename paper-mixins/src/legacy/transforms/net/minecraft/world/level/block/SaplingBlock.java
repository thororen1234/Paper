package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class SaplingBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert(
            //? if >= 1.21.3 {
            "after SaplingBlock/advanceTree(ServerLevel, BlockPos, net.minecraft.world.level.block.state.BlockState, RandomSource)/use blockstate",
            //?} else {
            /*"after SaplingBlock/advanceTree(ServerLevel, BlockPos, net.minecraft.world.level.block.state.BlockState, RandomSource)/call setBlockState",
            *///?}
            """
                                    world.checkCapturedTreeStateForObserverNotify(pos, (org.bukkit.craftbukkit.block.CraftBlockState) blockstate); // Paper - notify observers even if grow failed
        """);
    }
}
