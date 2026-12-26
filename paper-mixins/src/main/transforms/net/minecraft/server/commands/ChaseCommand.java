package io.papermc.paper.transforms.net.minecraft.server.commands;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ChaseCommand implements SourceMixin {

    @Override
    public void apply(final Source source) {
        //? if >= 26.4.1 {
        source.insert("after ChaseCommand/register(CommandDispatcher<CommandSourceStack>)/call literal [1/4]", """
                        .requires(Commands.hasPermission(net.minecraft.commands.CommandPermissionLevels.LEVEL_OWNERS)) // Paper - add permission requirement for consistency.
        """);
        //?} else {
        /*source.insert("after ChaseCommand/register(CommandDispatcher<CommandSourceStack>)/call literal [1/4]", """
                        .requires(Commands.hasPermission(Commands.LEVEL_OWNERS)) // Paper - add permission requirement for consistency.
        """);
        *///?}
    }
}
