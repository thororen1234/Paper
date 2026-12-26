package io.papermc.paper.transforms.net.minecraft.server.players;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class NameAndId implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after NameAndId/createOffline(String)", """

            // Paper start - utility method for common conversion back to the game profile
            public GameProfile toUncompletedGameProfile() {
                return new GameProfile(this.id, this.name);
            }
            // Paper end - utility method for common conversion back to the game profile
        """);
    }
}
