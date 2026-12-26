package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ArgumentBlock implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after ArgumentBlock/j", "after ArgumentBlock/k", """
            private final Map<IBlockState<?>, Comparable<?>> k = Maps.newLinkedHashMap(); // CraftBukkit - stable
        """);
        source.replace("after ArgumentBlock/l", "after ArgumentBlock/m", """
            private MinecraftKey m = new MinecraftKey(""); public MinecraftKey getBlockKey() { return this.m; } // Paper - OBFHELPER
        """);
        source.insert("before ArgumentBlock/d()", """
            public @Nullable MinecraftKey getTagKey() { return d(); } // Paper - OBFHELPER
        """);
        source.insert("before ArgumentBlock/a(boolean)", """
            public ArgumentBlock parse(boolean parseTile) throws CommandSyntaxException { return this.a(parseTile); } // Paper - OBFHELPER
        """);
        source.replace("ArgumentBlock/a(SuggestionsBuilder, IBlockState<T>)/t0", """
                    T t0 = (T) iterator.next(); // CraftBukkit - decompile error
        """);
        source.replace("ArgumentBlock/a(IBlockState<T>, String, int)/call set", """
                    this.o = (IBlockData) this.o.set(iblockstate, (T) optional.get()); // CraftBukkit - decompile error
        """);
        source.replace("after ArgumentBlock/a(StringBuilder, IBlockState<T>, Comparable<?>)/char_literal", "tail ArgumentBlock/a(StringBuilder, IBlockState<T>, Comparable<?>)", """
                stringbuilder.append(iblockstate.a((T) comparable)); // CraftBukkit - decompile error
        """);
    }
}
