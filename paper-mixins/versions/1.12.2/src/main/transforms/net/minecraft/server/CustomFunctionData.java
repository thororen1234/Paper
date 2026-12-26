package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CustomFunctionData implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after CustomFunctionData/h", "head CustomFunctionData/anonymous", """
            // CraftBukkit start
            private final ICommandListener i = new CustomFunctionListener();

            public class CustomFunctionListener implements ICommandListener {

                protected org.bukkit.command.CommandSender sender = new org.bukkit.craftbukkit.command.CraftFunctionCommandSender(this);
                // CraftBukkit end

        """);
        source.replace("head CustomFunctionData/anonymous/getWorld()", "tail CustomFunctionData/anonymous/getWorld()", """
                    return CustomFunctionData.this.c.worlds.get(0); // CraftBukkit
        """);
        source.replace("head CustomFunctionData/c()", "tail CustomFunctionData/c()", """
                return this.c.worlds.get(0).getGameRules().c("maxCommandChainLength"); // CraftBukkit
        """);
        source.replace("head CustomFunctionData/e()", "after CustomFunctionData/e()/s", """
                String s = this.c.worlds.get(0).getGameRules().get("gameLoopFunction"); // CraftBukkit
        """);
    }
}
