package io.papermc.paper.transforms.net.minecraft.world.entity.ai.attributes;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class AttributeMapBase implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("AttributeMapBase/b", """
            private final Map<AttributeBase, AttributeModifiable> b = Maps.newHashMap(); private final Map<AttributeBase, AttributeModifiable> attributeMap = b; // Paper - OBFHELPER
        """);
        source.insert("tail AttributeMapBase", """

            // Paper - start
            public void registerAttribute(AttributeBase attributeBase) {
                AttributeModifiable attributeModifiable = new AttributeModifiable(attributeBase, AttributeModifiable::getAttribute);
                attributeMap.put(attributeBase, attributeModifiable);
            }
            // Paper - end

        """);
    }
}
