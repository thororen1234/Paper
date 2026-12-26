package io.papermc.paper.transforms.net.minecraft.world.level.storage.loot;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class LootContext implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after LootContext/Builder/create(Optional<Identifier>)", """

                // Paper start - bypass level for fake context
                @Deprecated
                public LootContext createWithoutLevel() {
                    MinecraftServer server = MinecraftServer.getServer();
                    RandomSource random = Optional.ofNullable(this.random).orElseThrow();
                    return new LootContext(this.params, random, server.reloadableRegistries().lookup());
                }
                // Paper end - bypass level for fake context
        """);
    }
}
