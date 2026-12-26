package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CommandForceload implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("before CommandForceload/a(CommandListenerWrapper, ArgumentVec2I.a)/call o", "before CommandForceload/a(CommandListenerWrapper, ArgumentVec2I.a)/flag", """
                DimensionManager dimensionmanager = commandlistenerwrapper.getWorld().dimension; // CraftBukkit
        """);
        source.replace("head CommandForceload/a(CommandListenerWrapper)", "after CommandForceload/a(CommandListenerWrapper)/call o", """
                DimensionManager dimensionmanager = commandlistenerwrapper.getWorld().dimension; // CraftBukkit
        """);
        source.replace("head CommandForceload/b(CommandListenerWrapper)", "after CommandForceload/b(CommandListenerWrapper)/call o", """
                DimensionManager dimensionmanager = commandlistenerwrapper.getWorld().dimension; // CraftBukkit
        """);
        source.replace("CommandForceload/b(CommandListenerWrapper)/i", """
                longset.forEach((java.util.function.LongConsumer) (i) -> { // CraftBukkit - decompile error
        """);
        source.replace("CommandForceload/a(CommandListenerWrapper, ArgumentVec2I.a, ArgumentVec2I.a, boolean)/call o", """
                        DimensionManager dimensionmanager = commandlistenerwrapper.getWorld().dimension; // CraftBukkit
        """);
    }
}
