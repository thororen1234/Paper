package io.papermc.paper.transforms.net.minecraft.resources;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ResourceLocation implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("ResourceLocation/assertValidNamespace(String, String)/plus", """
                    throw new ResourceLocationException("Non [a-z0-9_.-] character in namespace of location: " + org.apache.commons.lang3.StringUtils.normalizeSpace(namespace) + ":" + org.apache.commons.lang3.StringUtils.normalizeSpace(path)); // Paper
        """);
        source.replace("ResourceLocation/assertValidPath(String, String)/plus", """
                    throw new ResourceLocationException("Non [a-z0-9/._-] character in path of location: " + namespace + ":" + org.apache.commons.lang3.StringUtils.normalizeSpace(path)); // Paper
        """);
    }
}
