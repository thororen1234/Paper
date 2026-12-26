package io.papermc.paper.transforms.net.minecraft.server.packs.repository;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ServerPacksSource implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("ServerPacksSource/createVanillaPackSource()/string_literal", "            .exposeNamespace(\"minecraft\", Identifier.PAPER_NAMESPACE) // Paper\n");
        source.replace("ServerPacksSource/createBuiltinPack(String, Pack.ResourcesSupplier, Component)/call readMetaAndCreate", """
                // Paper start - custom built-in pack
                final PackLocationInfo info;
                final PackSelectionConfig packConfig;
                if ("paper".equals(id)) {
                    info = new PackLocationInfo(id, name, PackSource.BUILT_IN, Optional.empty());
                    packConfig = new PackSelectionConfig(true, Pack.Position.TOP, true);
                } else {
                    info = createBuiltInPackLocation(id, name);
                    packConfig = FEATURE_SELECTION_CONFIG;
                }
                return Pack.readMetaAndCreate(info, resources, PackType.SERVER_DATA, packConfig);
                // Paper end - custom built-in pack
        """);
        source.replace("ServerPacksSource/createPackRepository(Path, DirectoryValidator)/new PackRepository", """
                return new PackRepository(validator, new ServerPacksSource(validator), new FolderRepositorySource(datapackDir, PackType.SERVER_DATA, PackSource.WORLD, validator)); // Paper - add validator
        """);
        source.replace("ServerPacksSource/createVanillaTrustedRepository()/path", """
                return new PackRepository(new DirectoryValidator(path -> true), new ServerPacksSource(new DirectoryValidator(path -> true))); // Paper - add validator
        """);
    }
}
