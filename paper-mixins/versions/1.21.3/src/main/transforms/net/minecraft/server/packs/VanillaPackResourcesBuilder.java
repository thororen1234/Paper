package io.papermc.paper.transforms.net.minecraft.server.packs;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class VanillaPackResourcesBuilder implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before VanillaPackResourcesBuilder/applyDevelopmentConfig()/return", """
                if (Boolean.getBoolean("Paper.pushPaperAssetsRoot")) {
                    try {
                        this.pushAssetPath(net.minecraft.server.packs.PackType.SERVER_DATA, net.minecraft.server.packs.VanillaPackResourcesBuilder.safeGetPath(java.util.Objects.requireNonNull(
                            // Important that this is a patched class
                            VanillaPackResourcesBuilder.class.getResource("/data/.paperassetsroot"), "Missing required .paperassetsroot file").toURI()).getParent());
                    } catch (java.net.URISyntaxException | IOException ex) {
                        throw new RuntimeException(ex);
                    }
                }
        """);
    }
}
