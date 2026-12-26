package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CustomFunction implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("head CustomFunction/b/a(CustomFunctionData, ICommandListener, ArrayDeque<CustomFunctionData.a>, int)", "tail CustomFunction/b/a(CustomFunctionData, ICommandListener, ArrayDeque<CustomFunctionData.a>, int)", """
                    // CraftBukkit start
                    org.bukkit.command.CommandSender sender;
                    if (icommandlistener instanceof CustomFunctionData.CustomFunctionListener) {
                        sender = ((CustomFunctionData.CustomFunctionListener) icommandlistener).sender;
                    } else {
                        sender = CommandBlockListenerAbstract.unwrapSender(icommandlistener);
                    }
                    CommandBlockListenerAbstract.executeSafely(icommandlistener, sender, this.a);
                    // CraftBukkit end
        """);
    }
}
