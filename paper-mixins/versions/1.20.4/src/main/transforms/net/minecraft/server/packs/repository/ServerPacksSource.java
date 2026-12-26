package io.papermc.paper.transforms.net.minecraft.server.packs.repository;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ServerPacksSource implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("ServerPacksSource/createVanillaPackSource()/string_literal", """
                    .exposeNamespace("minecraft", ResourceLocation.PAPER_NAMESPACE) // Paper
        """);
    }
}
