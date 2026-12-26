package io.papermc.paper.transforms.net.minecraft.server.commands;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CommandDifficulty implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before access world", """
        import net.minecraft.server.level.WorldServer;
        """);
        source.replace("before CommandDifficulty/a(CommandListenerWrapper, EnumDifficulty)/if", "before CommandDifficulty/a(CommandListenerWrapper, EnumDifficulty)/throw", """
                WorldServer world = commandlistenerwrapper.getWorld(); // Paper
                if (world.worldDataServer.getDifficulty() == enumdifficulty) { // Paper
        """);
        source.replace("CommandDifficulty/a(CommandListenerWrapper, EnumDifficulty)/call a", """
                    minecraftserver.a(world, enumdifficulty, true); // Paper
        """);
    }
}
