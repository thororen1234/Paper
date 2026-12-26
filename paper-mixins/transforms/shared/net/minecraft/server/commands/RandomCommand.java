package io.papermc.paper.transforms.net.minecraft.server.commands;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class RandomCommand implements SourceMixin {

    @Override
    public void apply(final Source source) {
        if (source.version().equals("26.3")) {
            source.replace("RandomCommand/register(CommandDispatcher<CommandSourceStack>)/call hasPermission", """
                                    .requires(stack -> stack.getBukkitSender().hasPermission("minecraft.command.random.reset")) // Paper - specific permissions for sub command
            """);
            source.replace("RandomCommand/drawRandomValueTree(String, boolean)/call hasPermission", """
                                        .requires(stack -> stack.getBukkitSender().hasPermission("minecraft.command.random.sequence." + (announce ? "roll" : "value"))) // Paper - specific permissions for sub command
            """);
        } else {
            source.replace("RandomCommand/register(CommandDispatcher<CommandSourceStack>)/call hasPermission", """
                                    .requires(new io.papermc.paper.command.brigadier.BukkitPermissionPredicate<>("minecraft.command.random.reset")) // Paper - specific permissions for sub command
            """);
            source.replace("RandomCommand/drawRandomValueTree(String, boolean)/call hasPermission", """
                                        .requires(new io.papermc.paper.command.brigadier.BukkitPermissionPredicate<>("minecraft.command.random.sequence." + (announce ? "roll" : "value"))) // Paper - specific permissions for sub command
            """);
        }
    }
}
