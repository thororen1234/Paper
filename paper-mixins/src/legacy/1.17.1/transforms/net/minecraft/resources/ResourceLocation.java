package io.papermc.paper.transforms.net.minecraft.resources;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ResourceLocation implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("after ResourceLocation/<init>(String[])/call isValidNamespace", "before ResourceLocation/<init>(String[])/call isValidPath", """
                    throw new ResourceLocationException("Non [a-z0-9_.-] character in namespace of location: " + org.apache.commons.lang3.StringUtils.normalizeSpace(this.namespace) + ":" + org.apache.commons.lang3.StringUtils.normalizeSpace(this.path)); // Paper
        """);
        source.replace("after ResourceLocation/<init>(String[])/call isValidPath", "tail ResourceLocation/<init>(String[])/block [3/3]", """
                    throw new ResourceLocationException("Non [a-z0-9/._-] character in path of location: " + this.namespace + ":" + org.apache.commons.lang3.StringUtils.normalizeSpace(this.path)); // Paper
        """);
    }
}
