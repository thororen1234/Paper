package io.papermc.paper.transforms.net.minecraft.world.level.block.state;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class IBlockDataHolder implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("IBlockDataHolder/anonymous/apply(Entry<IBlockState<?>, Comparable<?>>)/plus", """
                        return iblockstate.getName() + "=" + this.a((IBlockState) iblockstate, (Comparable) entry.getValue()); // Paper - decompile fix
        """);
        source.replace("before IBlockDataHolder/anonymous/a(IBlockState<T>, Comparable<?>)", "head IBlockDataHolder/anonymous/a(IBlockState<T>, Comparable<?>)", """
                private <T extends Comparable<T>> String a(IBlockState<T> iblockstate, T comparable) { // Paper - decompile error
        """);
        source.replace("head IBlockDataHolder/a(IBlockState<T>)", "tail IBlockDataHolder/a(IBlockState<T>)", """
                return this.set(iblockstate, a(iblockstate.getValues(), this.get(iblockstate))); // Paper - decompile error
        """);
        source.replace("head IBlockDataHolder/a(Collection<T>, T)", "after IBlockDataHolder/a(Collection<T>, T)/iterator", """
                Iterator<T> iterator = collection.iterator(); // Paper
        """);
        source.insert("before IBlockDataHolder/b(IBlockState<T>)", """
            public <T extends Comparable<T>> boolean contains(IBlockState<T> iblockstate) { return this.b(iblockstate); } // Paper - OBFHELPER
        """);
        source.replace("IBlockDataHolder/get(IBlockState<T>)/return", """
                    return iblockstate.getType().cast(comparable); // Paper - decompile error
        """);
        source.replace("head IBlockDataHolder/set(IBlockState<T>, V)/block [3/6]", "tail IBlockDataHolder/set(IBlockState<T>, V)/block [3/6]", """
                    return (S) this; // Paper - decompile error
        """);
        source.replace("IBlockDataHolder/a(Codec<O>, Function<O, S>)/s0", """
                    S s0 = function.apply(object); // Paper - decompile error
        """);
    }
}
