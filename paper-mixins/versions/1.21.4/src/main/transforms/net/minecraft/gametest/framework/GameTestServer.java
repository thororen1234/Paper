package io.papermc.paper.transforms.net.minecraft.gametest.framework;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class GameTestServer implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before GameTestServer/<init>(Thread, LevelStorageSource.LevelStorageAccess, PackRepository, WorldStem, Collection<TestFunction>, BlockPos)/use serverThread", """
                    null, // Paper
                    null, // Paper
        """);
        source.replace("head GameTestServer/initServer()/block", "after GameTestServer/initServer()/call loadLevel", """
                // Paper start
                this.setPlayerList(new PlayerList(this, this.registries(), this.playerDataStorage, 1) {
                    @Override
                    public void loadAndSaveFiles() {
                        throw new UnsupportedOperationException("Should not be called in a GameTestServer");
                    }
                });
                this.loadLevel("blah");
                // Paper end
        """);
        source.insert("before GameTestServer/isSingleplayerOwner(GameProfile)", """
            // Paper start
            @Override
            public org.bukkit.command.CommandSender getBukkitSender(final net.minecraft.commands.CommandSourceStack wrapper) {
                throw new UnsupportedOperationException("Not supported.");
            }
            // Paper end

        """);
    }
}
