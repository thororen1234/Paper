package io.papermc.paper.transforms.net.minecraft.server;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ItemWrittenBook implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before ItemWrittenBook/a(ItemStack, EntityHuman)/try", """
                                // CraftBukkit start
                                // Some commands use the worldserver variable but we leave it full of null values,
                                // so we must temporarily populate it with the world of the commandsender
                                WorldServer[] prev = MinecraftServer.getServer().worldServer;
                                MinecraftServer server = MinecraftServer.getServer();
                                server.worldServer = new WorldServer[server.worlds.size()];
                                server.worldServer[0] = (WorldServer) entityhuman.getWorld();
                                int bpos = 0;
                                for (int pos = 1; pos < server.worldServer.length; pos++) {
                                    WorldServer world = server.worlds.get(bpos++);
                                    if (server.worldServer[0] == world) {
                                        pos--;
                                        continue;
                                    }
                                    server.worldServer[pos] = world;
                                }
                                // CraftBukkit end
        """);
        source.insert("after ItemWrittenBook/a(ItemStack, EntityHuman)/try", """
                                finally { MinecraftServer.getServer().worldServer = prev; } // CraftBukkit
        """);
    }
}
