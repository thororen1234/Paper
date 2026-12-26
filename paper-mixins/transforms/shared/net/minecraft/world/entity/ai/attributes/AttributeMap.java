package io.papermc.paper.transforms.net.minecraft.world.entity.ai.attributes;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class AttributeMap implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.insert("after AttributeMap/apply(List<AttributeInstance.Packed>)", """

            // Paper - start - living entity allow attribute registration
            public void registerAttribute(Holder<Attribute> attributeBase) {
                AttributeInstance attributeModifiable = new AttributeInstance(attributeBase, AttributeInstance::getAttribute);
                attributes.put(attributeBase, attributeModifiable);
            }
            // Paper - end - living entity allow attribute registration

        """);
    }
}
