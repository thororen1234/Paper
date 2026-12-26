package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CommandAbstract implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("CommandAbstract/a(MinecraftServer, ICommandListener, String, Class<? extends T>)/return", """
                    return (T) object; // Paper - fix decompile error
        """);
        source.replace("head CommandAbstract/a(IBlockData, IBlockState<T>, Comparable<?>)", "tail CommandAbstract/a(IBlockData, IBlockState<T>, Comparable<?>)", """
                return iblockdata.set(iblockstate, (T) comparable); // Paper - fix decompiler error
        """);
        source.replace("after CommandAbstract/a(IBlockState<T>, String)/s", "tail CommandAbstract/a(IBlockState<T>, String)", """
                return iblockstate.b(s).orNull(); // Paper - fix decompiler error
        """);
        //? if >= 1.12.2 {
        source.insert("before CommandAbstract/a(String[], String[])", """
            public static List<String> getListMatchingLast(String[] args, String... matches) { return a(args, matches); } // Paper - OBFHELPER
        """);
        //?}
        source.replace("before CommandAbstract/compareTo(Object)", "head CommandAbstract/compareTo(Object)", """
            public int compareTo(ICommand object) { // Paper - fix decompile error
        """);
    }
}
