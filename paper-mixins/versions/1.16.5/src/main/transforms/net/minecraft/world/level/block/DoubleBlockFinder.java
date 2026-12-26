package io.papermc.paper.transforms.net.minecraft.world.level.block;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DoubleBlockFinder implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after DoubleBlockFinder/a(TileEntityTypes<S>, Function<IBlockData, DoubleBlockFinder.BlockType>, Function<IBlockData, EnumDirection>, BlockStateDirection, IBlockData, GeneratorAccess, BlockPosition, BiPredicate<GeneratorAccess, BlockPosition>)/call shift", "after DoubleBlockFinder/a(TileEntityTypes<S>, Function<IBlockData, DoubleBlockFinder.BlockType>, Function<IBlockData, EnumDirection>, BlockStateDirection, IBlockData, GeneratorAccess, BlockPosition, BiPredicate<GeneratorAccess, BlockPosition>)/iblockdata1", """
                        // Paper start
                        IBlockData iblockdata1 = generatoraccess.getTypeIfLoaded(blockposition1);
                        if (iblockdata1 == null) {
                            return new DoubleBlockFinder.Result.Single<>(s0);
                        }
                        // Paper end
        """);
    }
}
