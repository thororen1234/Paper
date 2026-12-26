package io.papermc.paper.transforms.net.minecraft.server.players;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class UserNameToIdResolver implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after UserNameToIdResolver/save()", """

            void save(boolean async); // Paper

            @org.jspecify.annotations.Nullable NameAndId getIfCached(String name); // Paper
        """);
    }
}
