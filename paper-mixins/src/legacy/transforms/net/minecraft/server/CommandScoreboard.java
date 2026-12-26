package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CommandScoreboard implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after CommandScoreboard/execute(MinecraftServer, ICommandListener, String[])/if [46/46]", """

                                // Paper start - Block setting options on our collideRule team as it is not persistent
                                if (astring[2].equals(MinecraftServer.getServer().getPlayerList().collideRuleTeamName)) {
                                    icommandlistener.sendMessage(new ChatMessage("You cannot set team options on the collideRule team"));
                                    return;
                                }
                                // Paper  end
        """);
        source.insert("before CommandScoreboard/f(ICommandListener, String[], int, MinecraftServer)/s2", """
                                if (!entity.world.paperConfig.nonPlayerEntitiesOnScoreboards && !(entity instanceof EntityHuman)) { continue; } // Paper
        """);
    }
}
