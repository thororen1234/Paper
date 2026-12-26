package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class DoubleBlockFinder implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after DoubleBlockFinder/a(TileEntityTypes<S>, Function<IBlockData, DoubleBlockFinder.BlockType>, Function<IBlockData, EnumDirection>, BlockStateDirection, IBlockData, GeneratorAccess, BlockPosition, BiPredicate<GeneratorAccess, BlockPosition>)/call shift", "before DoubleBlockFinder/a(TileEntityTypes<S>, Function<IBlockData, DoubleBlockFinder.BlockType>, Function<IBlockData, EnumDirection>, BlockStateDirection, IBlockData, GeneratorAccess, BlockPosition, BiPredicate<GeneratorAccess, BlockPosition>)/call getBlock", """
                        // Paper start - don't load chunks if the other side of the chest is in unloaded chunk
                        IBlockData iblockdata1 = generatoraccess.getTypeIfLoaded(blockposition1);
                        if (iblockdata1 == null) {
                            return new DoubleBlockFinder.Result.Single<>(s0);
                        }
                        // Paper end
        """);
    }
}
