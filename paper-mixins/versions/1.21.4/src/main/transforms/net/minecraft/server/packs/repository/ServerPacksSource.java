package io.papermc.paper.transforms.net.minecraft.server.packs.repository;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ServerPacksSource implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("ServerPacksSource/createVanillaPackSource()/string_literal", """
                    .exposeNamespace("minecraft", ResourceLocation.PAPER_NAMESPACE) // Paper
        """);
        source.replace("head ServerPacksSource/createBuiltinPack(String, Pack.ResourcesSupplier, Component)/block", "tail ServerPacksSource/createBuiltinPack(String, Pack.ResourcesSupplier, Component)", """
                // Paper start - custom built-in pack
                final PackLocationInfo info;
                final PackSelectionConfig packConfig;
                if ("paper".equals(id)) {
                    info = new PackLocationInfo(id, title, PackSource.BUILT_IN, Optional.empty());
                    packConfig = new PackSelectionConfig(true, Pack.Position.TOP, true);
                } else {
                    info = createBuiltInPackLocation(id, title);
                    packConfig = FEATURE_SELECTION_CONFIG;
                }
                return Pack.readMetaAndCreate(info, resources, PackType.SERVER_DATA, packConfig);
                // Paper end - custom built-in pack
        """);
    }
}
