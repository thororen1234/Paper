package io.papermc.paper.transforms.net.minecraft.resources;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class ResourceLocation implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("before ResourceLocation/namespace", """
            public static final String PAPER_NAMESPACE = "paper"; // Paper
        """);
        source.insert(
            //? if >= 1.21.1 {
            "before ResourceLocation/<init>(String, String)/access namespace",
            //?} else {
            /*"head ResourceLocation/<init>(String, String, ResourceLocation.Dummy)",
            *///?}
            """
                // Paper start - Validate ResourceLocation
                // Check for the max network string length (capped at Short.MAX_VALUE) as well as the max bytes of a StringTag (length written as an unsigned short)
                final String resourceLocation = namespace + ":" + path;
                if (resourceLocation.length() > Short.MAX_VALUE || io.netty.buffer.ByteBufUtil.utf8MaxBytes(resourceLocation) > 2 * Short.MAX_VALUE + 1) {
                    throw new ResourceLocationException("Resource location too long: " + resourceLocation);
                }
                // Paper end - Validate ResourceLocation
        """);
        source.replace("ResourceLocation/assertValidNamespace(String, String)/plus", """
                    throw new ResourceLocationException("Non [a-z0-9_.-] character in namespace of location: " + org.apache.commons.lang3.StringUtils.normalizeSpace(namespace) + ":" + org.apache.commons.lang3.StringUtils.normalizeSpace(path)); // Paper - Sanitize ResourceLocation error logging
        """);
        source.replace("ResourceLocation/assertValidPath(String, String)/plus", """
                    throw new ResourceLocationException("Non [a-z0-9/._-] character in path of location: " + namespace + ":" + org.apache.commons.lang3.StringUtils.normalizeSpace(path)); // Paper - Sanitize ResourceLocation error logging
        """);
    }
}
