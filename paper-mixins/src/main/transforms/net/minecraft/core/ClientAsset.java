package io.papermc.paper.transforms.net.minecraft.core;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ClientAsset implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("ClientAsset/ResourceTexture/<init>(Identifier)/call this", """
                    this(texture, texture.withPath(path -> "textures/" + path + ".png")); // Paper - diff on change - io.papermc.paper.registry.data.client.ClientAssetImpl#pathFromIdentifier
        """);
    }
}
