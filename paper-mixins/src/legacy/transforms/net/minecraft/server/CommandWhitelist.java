package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class CommandWhitelist implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before CommandWhitelist/execute(MinecraftServer, ICommandListener, String[])/call getProfile", """
                            // Paper start - Handle offline mode as well
                            /*
        """);
        source.insert("after CommandWhitelist/execute(MinecraftServer, ICommandListener, String[])/call addWhitelist", """
                            */
                            this.whitelist(minecraftserver, astring[1], true);
                            // Paper end
        """);
        source.insert("before CommandWhitelist/execute(MinecraftServer, ICommandListener, String[])/call getWhitelist", """
                            // Paper start - Handle offline mode as well
                            /*
        """);
        source.insert("after CommandWhitelist/execute(MinecraftServer, ICommandListener, String[])/call removeWhitelist", """

                            */
                            this.whitelist(minecraftserver, astring[1], false);
                            // Paper end
        """);
        source.insert("tail CommandWhitelist", """

            // Paper start
            /**
             * Adds or removes a player from the game whitelist
             *
             * @param mcserver running instance of MinecraftServer
             * @param playerName the player we're going to be whitelisting
             * @param add whether we're adding or removing from the whitelist
             */
            private void whitelist(MinecraftServer mcserver, String playerName, boolean add) throws CommandException {
                if (mcserver.getOnlineMode()) {
                    // The reason we essentially copy/pasta NMS code here is because the NMS online-only version
                    // is capable of providing feedback to the person running the command based on whether or
                    // not the player is a real online-mode account
                    GameProfile gameprofile = mcserver.getUserCache().getProfile(playerName);
                    if (gameprofile == null) {
                        if (add) {
                            throw new CommandException("commands.whitelist.add.failed", new Object[] { playerName});
                        } else {
                            throw new CommandException("commands.whitelist.remove.failed", new Object[] { playerName});
                        }
                    }

                    if (add) {
                        mcserver.getPlayerList().addWhitelist(gameprofile);
                    } else {
                        mcserver.getPlayerList().removeWhitelist(gameprofile);
                    }
                } else {
                    // versus our offline version, which will always report success all of the time
                    org.bukkit.OfflinePlayer offlinePlayer = org.bukkit.Bukkit.getOfflinePlayer(playerName);
                    if (add) {
                        offlinePlayer.setWhitelisted(true);
                    } else {
                        offlinePlayer.setWhitelisted(false);
                    }
                }
            }
            // Paper end
        """);
    }
}
