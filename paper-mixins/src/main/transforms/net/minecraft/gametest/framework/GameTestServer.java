package io.papermc.paper.transforms.net.minecraft.gametest.framework;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class GameTestServer implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before GameTestServer/<init>(Thread, LevelStorageSource.LevelStorageAccess, PackRepository, WorldStem, Optional<String>, boolean, int)/use serverThread", """
                    null, // Paper
                    null, // Paper
        """);
        source.replace("GameTestServer/initServer()/call registries", """
                // Paper start
                this.setPlayerList(new PlayerList(this, this.registries(), this.playerDataStorage, new EmptyNotificationService()) {
                    @Override
                    public void loadAndSaveFiles() {
                        throw new UnsupportedOperationException("Should not be called in a GameTestServer");
                    }
                });
                this.initPostWorld();
        """);
        source.replace("GameTestServer/initServer()/call loadLevel", """
                this.loadLevel("blah");
                // Paper end
        """);
        source.insert("before GameTestServer/isSingleplayerOwner(NameAndId)", """
            // Paper start
            @Override
            public org.bukkit.command.CommandSender getBukkitSender(final net.minecraft.commands.CommandSourceStack wrapper) {
                throw new UnsupportedOperationException("Not supported.");
            }
            // Paper end

        """);
        source.insert("after GameTestServer/MockUserNameToIdResolver/save()", """

                // Paper start
                @Override
                public void save(final boolean async) {
                }

                @Override
                public @Nullable NameAndId getIfCached(final String name) {
                    return this.get(name).orElse(null);
                }
                // Paper end
        """);
    }
}
