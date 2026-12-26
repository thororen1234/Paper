package io.papermc.paper.transforms.net.minecraft.world.entity.ai.attributes;

import io.papermc.paper.structural.Source;
import io.papermc.paper.structural.SourceMixin;

public final class AttributeInstance implements SourceMixin {

    @Override
    public void apply(final Source source) {
        source.replace("AttributeInstance/calculateValue()/use attributeModifier", """
                    baseValue += attributeModifier.amount(); // Paper - destroy speed API - diff on change
        """);
        source.replace("AttributeInstance/calculateValue()/multiply", """
                    d += baseValue * attributeModifier1.amount(); // Paper - destroy speed API - diff on change
        """);
        source.replace("AttributeInstance/calculateValue()/plus", """
                    d *= 1.0 + attributeModifier1.amount(); // Paper - destroy speed API - diff on change
        """);
        source.replace("before AttributeInstance/calculateValue()/return", "tail AttributeInstance/calculateValue()", """
                return this.attribute.value().sanitizeValue(d); // Paper - destroy speed API - diff on change
        """);
    }
}
