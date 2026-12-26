package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class BlockDataAbstract implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head BlockDataAbstract/anonymous/a(IBlockState<T>, Comparable<?>)", "tail BlockDataAbstract/anonymous/a(IBlockState<T>, Comparable<?>)", """
                    return iblockstate.a((T) comparable); // Paper - decompiler fix
        """);
        source.replace("head BlockDataAbstract/a(IBlockState<T>)", "tail BlockDataAbstract/a(IBlockState<T>)", """
                return this.set(iblockstate, a(iblockstate.getValues(), this.get(iblockstate))); // Paper - decompile fix
        """);
        source.replace("head BlockDataAbstract/a(Collection<T>, T)", "after BlockDataAbstract/a(Collection<T>, T)/iterator", """
                Iterator<T> iterator = collection.iterator(); // Paper - decompiler fix
        """);
        source.insert("before BlockDataAbstract/b(IBlockState<T>)", """
            public final <T extends Comparable<T>> boolean hasProperty(IBlockState<T> iblockstate) { return this.b(iblockstate); } // Paper - OBFHELPER
        """);
        source.replace("BlockDataAbstract/get(IBlockState<T>)/return", """
                    return iblockstate.b().cast(comparable); // Paper - decompiler fix
        """);
        source.replace("head BlockDataAbstract/set(IBlockState<T>, V)/block [3/6]", "tail BlockDataAbstract/set(IBlockState<T>, V)/block [3/6]", """
                    return (S) this; // Paper - decompiler fix
        """);
    }
}
