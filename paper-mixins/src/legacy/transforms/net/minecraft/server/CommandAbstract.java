package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CommandAbstract implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("CommandAbstract/a(MinecraftServer, ICommandListener, String, Class<? extends T>)/return", """
                    return (T) object; // Paper - fix decompile error
        """);
        source.replace("before CommandAbstract/compareTo(Object)", "head CommandAbstract/compareTo(Object)", """
            public int compareTo(ICommand object) { // Paper - fix decompile error
        """);
    }
}
